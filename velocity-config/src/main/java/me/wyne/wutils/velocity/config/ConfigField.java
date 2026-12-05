package me.wyne.wutils.velocity.config;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.Collection;

/**
 * A single {@link ConfigEntry}-annotated field resolved via reflection, along with its rendered YAML
 * value and metadata needed to generate and reload its config entry.
 */
public record ConfigField(
        @NotNull Object holder,
        @NotNull Field field,
        @NotNull String path,
        @Nullable String value,
        @NotNull String comment,
        boolean load,
        boolean rawYaml
) {

    public ConfigField(@NotNull Object holder, @NotNull Field field, @NotNull String path, @Nullable String value, @NotNull String comment, boolean load) {
        this(holder, field, path, value, comment, load, false);
    }

    public @NotNull String generateConfigLine() {
        StringBuilder sb = new StringBuilder();
        if (!comment.isEmpty()) {
            for (String line : comment.split("\n")) {
                sb.append("  # ").append(line).append("\n");
            }
        }
        String key = path.substring(path.lastIndexOf('.') + 1);
        sb.append("  ").append(key).append(": ");
        if (rawYaml) {
            sb.append(value != null ? value : "");
        } else if (field.getType() == String.class) {
            String escaped = value == null ? "" : value.replace("'", "''");
            sb.append("'").append(escaped).append("'");
        } else if (Collection.class.isAssignableFrom(field.getType())) {
            sb.append(value != null ? value : "[]");
        } else {
            sb.append(value);
        }
        return sb.toString();
    }

}
