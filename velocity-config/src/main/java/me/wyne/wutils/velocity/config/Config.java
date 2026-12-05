package me.wyne.wutils.velocity.config;

import me.wyne.wutils.velocity.config.configurable.ConfigDeserializable;
import me.wyne.wutils.velocity.config.configurable.ConfigSerializable;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.config.Configurator;
import org.javatuples.Pair;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

/**
 * Registers {@link ConfigEntry}-annotated fields and drives config generation and reloading for Velocity plugins.
 */
public class Config {

    public static final @NotNull Config global = new Config();
    public @NotNull Logger logger = LoggerFactory.getLogger(Config.class);

    private ConfigGenerator configGenerator;
    private final Map<String, Set<ConfigField>> registeredConfigFields = new LinkedHashMap<>();

    static {
        try {
            Configurator.setLevel("ru.vyarus", Level.WARN);
            Configurator.setLevel(LogManager.getLogger("ru.vyarus"), Level.WARN);
        } catch (NoClassDefFoundError | NoSuchMethodError ignored) {
        }
    }

    public void setConfigGenerator(@NotNull File configFile, @NotNull File defaultConfigFile) {
        configGenerator = new ConfigGenerator(configFile, defaultConfigFile, logger);
    }

    public void setConfigGenerator(@NotNull Path dataDirectory, @NotNull ClassLoader resourceLoader, @NotNull String configPath) {
        Path defaultConfigPath = dataDirectory.resolve("defaults").resolve(configPath);
        File defaultConfig = defaultConfigPath.toFile();
        try {
            Files.createDirectories(defaultConfigPath.getParent());
            try (InputStream resource = Objects.requireNonNull(
                    resourceLoader.getResourceAsStream(configPath),
                    "Bundled config resource not found: " + configPath)) {
                Files.copy(resource, defaultConfigPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            logger.error("An exception occurred trying to load default config for WUtils Velocity config", e);
        }
        setConfigGenerator(dataDirectory.resolve(configPath).toFile(), defaultConfig);
    }

    public void registerConfigObject(@NotNull Object object) {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(ConfigEntry.class)) {
                continue;
            }
            Pair<String, ConfigField> sectioned = ConfigFieldParser.getSectionedConfigField(object, field, logger);
            registerConfigField(sectioned.getValue0(), sectioned.getValue1());
        }
    }

    public void registerConfigField(@NotNull String section, @NotNull ConfigField field) {
        registeredConfigFields.computeIfAbsent(section, k -> new LinkedHashSet<>()).add(field);
    }

    public void reloadConfig(@NotNull YamlSection config) {
        registeredConfigFields.values()
                .stream()
                .flatMap(Collection::stream)
                .filter(ConfigField::load)
                .forEachOrdered(configField -> applyField(config, configField));
    }

    public void loadConfig(@NotNull YamlSection config, @NotNull Object object) {
        registeredConfigFields.values()
                .stream()
                .flatMap(Collection::stream)
                .filter(ConfigField::load)
                .filter(configField -> configField.holder() == object)
                .forEachOrdered(configField -> applyField(config, configField));
    }

    private void applyField(@NotNull YamlSection config, @NotNull ConfigField configField) {
        configField.field().setAccessible(true);
        try {
            if (!config.contains(configField.path())) {
                return;
            }
            Object rawValue = config.get(configField.path());
            Object fieldValue = configField.field().get(configField.holder());
            if (fieldValue instanceof ConfigDeserializable deserializable) {
                if (rawValue instanceof Map<?, ?>) {
                    deserializable.fromConfig(config.getSection(configField.path()));
                } else {
                    deserializable.fromConfig(rawValue);
                }
            } else if (fieldValue instanceof ConfigSerializable) {
                return;
            } else {
                Object coerced = coerce(rawValue, configField.field().getType());
                configField.field().set(configField.holder(), coerced);
            }
        } catch (IllegalAccessException | IllegalArgumentException e) {
            logger.error("An exception occurred trying to load config field '{}'", configField.field().getName(), e);
        }
    }

    private static Object coerce(Object raw, Class<?> targetType) {
        if (raw == null) {
            return null;
        }
        if (targetType == String.class) {
            return String.valueOf(raw);
        }
        if ((targetType == int.class || targetType == Integer.class) && raw instanceof Number n) {
            return n.intValue();
        }
        if ((targetType == long.class || targetType == Long.class) && raw instanceof Number n) {
            return n.longValue();
        }
        if ((targetType == double.class || targetType == Double.class) && raw instanceof Number n) {
            return n.doubleValue();
        }
        if ((targetType == float.class || targetType == Float.class) && raw instanceof Number n) {
            return n.floatValue();
        }
        if ((targetType == short.class || targetType == Short.class) && raw instanceof Number n) {
            return n.shortValue();
        }
        if ((targetType == byte.class || targetType == Byte.class) && raw instanceof Number n) {
            return n.byteValue();
        }
        if ((targetType == boolean.class || targetType == Boolean.class) && raw instanceof String s) {
            return Boolean.parseBoolean(s);
        }
        if (targetType.isEnum() && raw instanceof String s) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object enumVal = Enum.valueOf((Class<? extends Enum>) targetType, s.trim().toUpperCase(Locale.ROOT));
            return enumVal;
        }
        return raw;
    }

    public void generateConfig(boolean backup, @NotNull Map<@NotNull String, @NotNull String> replaceVars, @NotNull List<@NotNull String> deleteProps) {
        if (configGenerator == null) {
            logger.error("Trying to generate config, but configGenerator is null");
            return;
        }
        deleteProps.add("regenerate");
        configGenerator.copyDefaultConfig();
        configGenerator.writeConfigSections(ConfigFieldParser.getConfigSections(registeredConfigFields));
        configGenerator.generateConfig(backup, replaceVars, deleteProps);
    }

    public void generateConfig() {
        generateConfig(true, new HashMap<>(), new ArrayList<>());
    }

    public void clear() {
        registeredConfigFields.clear();
    }

}
