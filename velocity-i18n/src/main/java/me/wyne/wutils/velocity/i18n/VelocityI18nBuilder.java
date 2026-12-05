package me.wyne.wutils.velocity.i18n;

import me.wyne.wutils.velocity.config.YamlSection;
import me.wyne.wutils.velocity.i18n.language.Language;
import me.wyne.wutils.velocity.i18n.language.YamlLanguage;
import me.wyne.wutils.velocity.i18n.language.interpretation.BaseInterpreter;
import me.wyne.wutils.velocity.i18n.language.interpretation.ComponentInterpreter;
import me.wyne.wutils.velocity.i18n.language.interpretation.MiniMessageInterpreter;
import me.wyne.wutils.velocity.i18n.language.interpretation.StringInterpreter;
import me.wyne.wutils.velocity.i18n.language.validation.EmptyValidator;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.config.Configurator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Fluent builder for Velocity {@link I18n} mirroring WUtils' {@code PluginI18nBuilder}.
 */
public class VelocityI18nBuilder {

    private final Path dataDirectory;
    private final ClassLoader resourceLoader;
    private final @Nullable YamlSection pluginConfig;

    private Logger logger = LoggerFactory.getLogger(VelocityI18nBuilder.class);
    private final Map<String, Language> languageMap = new LinkedHashMap<>();
    private @Nullable String defaultLanguageCode;
    private StringInterpreter stringInterpreter = new BaseInterpreter(new EmptyValidator());
    private ComponentInterpreter componentInterpreter = new MiniMessageInterpreter(new EmptyValidator());
    private boolean usePlayerLanguage = true;

    static {
        try {
            Configurator.setLevel("ru.vyarus", Level.WARN);
            Configurator.setLevel(LogManager.getLogger("ru.vyarus"), Level.WARN);
        } catch (NoClassDefFoundError | NoSuchMethodError ignored) {
        }
    }

    public VelocityI18nBuilder(@NotNull Path dataDirectory, @NotNull ClassLoader resourceLoader, @Nullable YamlSection pluginConfig) {
        this.dataDirectory = dataDirectory;
        this.resourceLoader = resourceLoader;
        this.pluginConfig = pluginConfig;
    }

    public @NotNull VelocityI18nBuilder setLogger(@NotNull Logger logger) {
        this.logger = logger;
        return this;
    }

    public @NotNull VelocityI18nBuilder setStringInterpreter(@NotNull StringInterpreter stringInterpreter) {
        this.stringInterpreter = stringInterpreter;
        return this;
    }

    public @NotNull VelocityI18nBuilder setComponentInterpreter(@NotNull ComponentInterpreter componentInterpreter) {
        this.componentInterpreter = componentInterpreter;
        return this;
    }

    public @NotNull VelocityI18nBuilder setDefaultLanguageCode(@NotNull String defaultLanguageCode) {
        this.defaultLanguageCode = defaultLanguageCode.toLowerCase(Locale.ROOT);
        return this;
    }

    public @NotNull VelocityI18nBuilder setUsePlayerLanguage(boolean usePlayerLanguage) {
        this.usePlayerLanguage = usePlayerLanguage;
        return this;
    }

    /**
     * Copies a bundled YAML language resource (e.g. {@code "lang/ru.yml"}) into {@code <dataDir>/lang/},
     * mirrors it under {@code <dataDir>/defaults/} and loads it with auto-backfill for missing keys.
     */
    public @NotNull VelocityI18nBuilder loadLanguage(@NotNull String resourcePath) {
        Path livePath = dataDirectory.resolve(resourcePath);
        Path defaultPath = dataDirectory.resolve("defaults").resolve(resourcePath);
        try {
            Files.createDirectories(livePath.getParent());
            Files.createDirectories(defaultPath.getParent());
            try (InputStream resource = Objects.requireNonNull(
                    resourceLoader.getResourceAsStream(resourcePath),
                    "Language resource not found: " + resourcePath)) {
                Files.copy(resource, defaultPath, StandardCopyOption.REPLACE_EXISTING);
            }
            if (!Files.exists(livePath)) {
                Files.copy(defaultPath, livePath);
            }
        } catch (IOException e) {
            logger.error("Failed preparing language resource '{}'", resourcePath, e);
        }
        Language defaultLang = new YamlLanguage(defaultPath.toFile(), logger);
        registerLanguage(new YamlLanguage(defaultLang, livePath.toFile(), logger));
        return this;
    }

    public @NotNull VelocityI18nBuilder loadLanguages(@NotNull File directory) {
        if (!directory.exists()) {
            directory.mkdirs();
        }
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && (file.getName().endsWith(".yml") || file.getName().endsWith(".yaml"))) {
                    registerLanguage(new YamlLanguage(file, logger));
                }
            }
        }
        return this;
    }

    private void registerLanguage(@NotNull Language language) {
        String code = language.getLanguageCode().toLowerCase(Locale.ROOT);
        languageMap.putIfAbsent(code, language);
    }

    public @NotNull I18n build() {
        loadLanguages(dataDirectory.resolve("lang").toFile());
        String resolvedCode = defaultLanguageCode;
        if (resolvedCode == null && pluginConfig != null) {
            String configLang = pluginConfig.getString("lang", "ru.yml");
            resolvedCode = YamlLanguage.stripExtension(configLang).toLowerCase(Locale.ROOT);
        }
        Language defaultLang = resolvedCode != null ? languageMap.get(resolvedCode) : null;
        if (defaultLang == null && !languageMap.isEmpty()) {
            defaultLang = languageMap.values().iterator().next();
            logger.warn("Default language '{}' not found, falling back to '{}'", resolvedCode, defaultLang.getLanguageCode());
        }
        Objects.requireNonNull(defaultLang, "No languages loaded for Velocity I18n");
        return new I18n(languageMap, defaultLang, stringInterpreter, componentInterpreter, usePlayerLanguage);
    }

}
