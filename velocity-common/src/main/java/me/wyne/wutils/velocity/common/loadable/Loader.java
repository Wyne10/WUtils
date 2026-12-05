package me.wyne.wutils.velocity.common.loadable;

import me.wyne.wutils.velocity.common.plugin.CompositeVelocityPlugin;
import me.wyne.wutils.velocity.config.YamlSection;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Drives registered {@link Loadable}s from registered {@link YamlSection}s in ascending priority order.
 */
public class Loader {

    public static final @NotNull String DEFAULT_PATH = "config.yml";
    public static final @NotNull Loader global = new Loader();

    private final Map<String, YamlSection> configMap = new HashMap<>();
    private final Map<Loadable, String> loadableMap = new LinkedHashMap<>();

    public void registerLoadable(@NotNull Loadable loadable) {
        loadableMap.put(loadable, loadable.getPath());
    }

    public void registerConfig(@NotNull String path, @NotNull YamlSection config) {
        configMap.put(path, config);
    }

    public void load(@NotNull CompositeVelocityPlugin<?> plugin) {
        loadableMap.entrySet().stream()
                .sorted(Comparator.comparingInt(entry -> entry.getKey().getPriority()))
                .forEachOrdered(entry -> {
                    YamlSection section = configMap.get(entry.getValue());
                    if (section == null) {
                        return;
                    }
                    if (entry.getKey().isLate()) {
                        plugin.getServer().getScheduler()
                                .buildTask(plugin, () -> entry.getKey().load(section))
                                .schedule();
                    } else {
                        entry.getKey().load(section);
                    }
                });
        loadableMap.keySet().removeIf(loadable -> !loadable.persist());
    }

    public void clear() {
        configMap.clear();
        loadableMap.clear();
    }

}
