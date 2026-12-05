package me.wyne.wutils.velocity.config;

import me.wyne.wutils.velocity.config.configurable.ConfigSerializable;
import org.javatuples.Pair;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.*;

/**
 * Resolves {@link ConfigEntry}-annotated fields into {@link ConfigField}s and {@link ConfigSection}s.
 */
public class ConfigFieldParser {

    public static @NotNull ConfigField getConfigField(@NotNull Object holder, @NotNull Field field, @NotNull Logger logger) {
        field.setAccessible(true);
        ConfigEntry configEntry = field.getAnnotation(ConfigEntry.class);
        String path = configEntry.path().isEmpty() ? field.getName() : configEntry.path();
        String value = null;
        boolean rawYaml = false;
        try {
            Object raw = field.get(holder);
            if (raw instanceof ConfigSerializable serializable) {
                value = serializable.toConfig(configEntry);
                rawYaml = true;
            } else if (raw instanceof Collection<?> collection) {
                value = renderCollection(collection);
                rawYaml = true;
            } else {
                value = raw != null ? raw.toString() : "";
            }
        } catch (IllegalAccessException e) {
            logger.error("An exception occurred trying to parse reflected field to ConfigField", e);
        }
        String primary = configEntry.section()
                .substring(0, configEntry.section().contains(".") ? configEntry.section().indexOf('.') : configEntry.section().length())
                .replaceAll(" ", "")
                .toLowerCase(Locale.ROOT);
        return new ConfigField(holder, field, primary + "." + path, value, configEntry.comment(), configEntry.load(), rawYaml);
    }

    private static String renderCollection(Collection<?> collection) {
        if (collection.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        for (Object item : collection) {
            sb.append("\n    - ");
            if (item instanceof String s) {
                sb.append("'").append(s.replace("'", "''")).append("'");
            } else {
                sb.append(item);
            }
        }
        return sb.toString();
    }

    public static @NotNull Pair<@NotNull String, @NotNull ConfigField> getSectionedConfigField(@NotNull Object holder, @NotNull Field field, @NotNull Logger logger) {
        return new Pair<>(field.getAnnotation(ConfigEntry.class).section(), getConfigField(holder, field, logger));
    }

    public static @NotNull Set<@NotNull ConfigSection> getConfigSections(@NotNull Map<@NotNull String, @NotNull Set<@NotNull ConfigField>> registeredConfigFields) {
        Map<String, ConfigSection> result = new LinkedHashMap<>();
        registeredConfigFields.forEach((section, fields) -> {
            String primarySection = getPrimarySection(section);
            String subSection = getSubSection(section);
            result.computeIfAbsent(primarySection, ConfigSection::new);
            fields.forEach(field -> result.get(primarySection).addField(subSection, field));
        });
        return new LinkedHashSet<>(result.values());
    }

    private static @NotNull String getPrimarySection(@NotNull String section) {
        String[] sectionPath = section.split("\\.");
        return sectionPath.length > 0 ? sectionPath[0] : "";
    }

    private static @NotNull String getSubSection(@NotNull String section) {
        String[] sectionPath = section.split("\\.");
        return sectionPath.length > 1 ? sectionPath[1] : "";
    }

}
