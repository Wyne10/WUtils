package me.wyne.wutils.velocity.common.plugin;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.scheduler.ScheduledTask;
import me.wyne.wutils.velocity.common.terminable.CompositeTerminable;
import me.wyne.wutils.velocity.common.terminable.TerminableConsumer;
import me.wyne.wutils.velocity.common.terminable.TerminableModule;
import me.wyne.wutils.velocity.config.YamlDocument;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Base Velocity plugin class mirroring WUtils' {@code CompositeJavaPlugin}: provides the ordered
 * {@link Step}/{@link StepScope} lifecycle pipeline, YAML config management and a bound
 * {@link TerminableConsumer} registry.
 */
public abstract class CompositeVelocityPlugin<T extends CompositeVelocityPlugin<T>> implements TerminableConsumer {

    private final ProxyServer server;
    private final Logger slf4jLogger;
    private final Path dataDirectory;

    private CompositeTerminable terminableRegistry;
    private YamlDocument config = new YamlDocument();
    private final Set<PluginStep<T>> steps = new LinkedHashSet<>();

    protected CompositeVelocityPlugin(@NotNull ProxyServer server, @NotNull Logger slf4jLogger, @NotNull Path dataDirectory) {
        this.server = server;
        this.slf4jLogger = slf4jLogger;
        this.dataDirectory = dataDirectory;
        this.terminableRegistry = CompositeTerminable.create();
    }

    public void init() {}

    @Subscribe
    public final void onProxyInitialize(ProxyInitializeEvent event) {
        loadAnnotations();
        init();
        runSteps(StepScope.LOAD);
        ScheduledTask cleanupTask = server.getScheduler()
                .buildTask(this, () -> terminableRegistry.cleanup())
                .delay(10, TimeUnit.SECONDS)
                .repeat(30, TimeUnit.SECONDS)
                .schedule();
        terminableRegistry.bind(cleanupTask::cancel);
        runSteps(StepScope.ENABLE);
    }

    @Subscribe
    public final void onProxyShutdown(ProxyShutdownEvent event) {
        runSteps(StepScope.DISABLE);
        terminableRegistry.closeAndReport(slf4jLogger);
    }

    public void reload() {
        server.getEventManager().fireAndForget(new VelocityPluginReloadEvent(this));
        runSteps(StepScope.RELOAD);
    }

    public void saveDefaultConfig() {
        saveResource("config.yml", false);
        reloadConfig();
    }

    public void saveResource(@NotNull String resourcePath, boolean replace) {
        Path target = dataDirectory.resolve(resourcePath);
        if (Files.exists(target) && !replace) {
            return;
        }
        try {
            Files.createDirectories(target.getParent());
            try (InputStream in = Objects.requireNonNull(
                    getClass().getClassLoader().getResourceAsStream(resourcePath),
                    "Bundled resource not found: " + resourcePath)) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            slf4jLogger.error("Failed saving resource '{}'", resourcePath, e);
        }
    }

    public void reloadConfig() {
        File configFile = dataDirectory.resolve("config.yml").toFile();
        this.config = YamlDocument.load(configFile);
    }

    public @NotNull YamlDocument getConfig() {
        return config;
    }

    public @NotNull ProxyServer getServer() {
        return server;
    }

    public @NotNull Logger getSLF4JLogger() {
        return slf4jLogger;
    }

    public @NotNull Path getDataDirectory() {
        return dataDirectory;
    }

    public @NotNull File getDataFolder() {
        return dataDirectory.toFile();
    }

    public void addStep(@NotNull PluginStep<T> step) {
        steps.add(step);
    }

    @SafeVarargs
    public final void addSteps(@NotNull PluginStep<T>... steps) {
        this.steps.addAll(List.of(steps));
    }

    @SuppressWarnings("unchecked")
    protected void runSteps(@NotNull StepScope scope) {
        steps.stream()
                .filter(step -> step.getScope() == scope)
                .sorted(Comparator.comparingInt(PluginStep::getPriority))
                .forEachOrdered(step -> step.run((T) this));
    }

    private void loadAnnotations() {
        for (Method method : getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(Step.class)) {
                addStep(new AnnotationStep<>(method));
            }
        }
    }

    @Override
    public @NotNull <C extends AutoCloseable> C bind(@NotNull C terminable) {
        return terminableRegistry.bind(terminable);
    }

    @Override
    public @NotNull <M extends TerminableModule> M bindModule(@NotNull M module) {
        return terminableRegistry.bindModule(module);
    }

}
