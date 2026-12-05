package me.wyne.wutils.velocity.config.configurable;

import me.wyne.wutils.velocity.config.ConfigEntry;
import org.javatuples.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Builds generated YAML text from an ordered set of {@code path: value} lines without Guava/Bukkit dependencies.
 */
@SuppressWarnings("UnusedReturnValue")
public class ConfigBuilder {

    public static final int DEFAULT_DEPTH = 2;

    private final Map<Pair<Integer, String>, String> valueMap = new LinkedHashMap<>();

    public <T> @NotNull ConfigBuilder append(@NotNull String path, @Nullable T value) {
        return append(DEFAULT_DEPTH, path, value);
    }

    public <T> @NotNull ConfigBuilder append(int depth, @NotNull String path, @Nullable T value) {
        if (value == null) {
            return this;
        }
        if (value instanceof Collection<?> col) {
            return appendCollection(depth, path, col);
        }
        String formatted = value instanceof String str ? "'" + str.replace("'", "''") + "'" : value.toString();
        valueMap.put(new Pair<>(depth, path), formatted);
        return this;
    }

    public @NotNull ConfigBuilder appendString(@NotNull String path, @Nullable String value) {
        return appendString(DEFAULT_DEPTH, path, value);
    }

    public @NotNull ConfigBuilder appendString(int depth, @NotNull String path, @Nullable String value) {
        if (value == null) {
            return this;
        }
        valueMap.put(new Pair<>(depth, path), value);
        return this;
    }

    public <T> @NotNull ConfigBuilder appendIfNotEqual(@NotNull String path, @Nullable T value, @NotNull T otherValue) {
        return appendIfNotEqual(DEFAULT_DEPTH, path, value, otherValue);
    }

    public <T> @NotNull ConfigBuilder appendIfNotEqual(int depth, @NotNull String path, @Nullable T value, @NotNull T otherValue) {
        if (value == null || value.equals(otherValue)) {
            return this;
        }
        return append(depth, path, value);
    }

    public @NotNull ConfigBuilder appendCollection(@NotNull String path, @NotNull Collection<?> value) {
        return appendCollection(DEFAULT_DEPTH, path, value);
    }

    public @NotNull ConfigBuilder appendCollection(int depth, @NotNull String path, @NotNull Collection<?> value) {
        if (value.isEmpty()) {
            return appendString(depth, path, "[]");
        }
        StringBuilder sb = new StringBuilder();
        String indent = " ".repeat((depth + 1) * 2);
        for (Object item : value) {
            sb.append("\n").append(indent).append("- ");
            if (item instanceof String s) {
                sb.append("'").append(s.replace("'", "''")).append("'");
            } else {
                sb.append(item);
            }
        }
        valueMap.put(new Pair<>(depth, path), sb.toString());
        return this;
    }

    public @NotNull ConfigBuilder appendComposite(int depth, @NotNull String path, @NotNull CompositeConfigSerializable value, @NotNull ConfigEntry configEntry) {
        String rendered = value.toConfig(depth + 1, configEntry);
        if (!rendered.isEmpty()) {
            return appendString(depth, path, rendered);
        }
        return this;
    }

    public @NotNull String build() {
        return build(false, false);
    }

    public @NotNull String buildNoSpace() {
        return build(true, false);
    }

    public @NotNull String buildNoTrail() {
        return build(false, true);
    }

    public @NotNull String build(boolean skipSpace, boolean skipTrailing) {
        if (valueMap.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (!skipSpace) {
            sb.append("\n");
        }
        int i = 0;
        for (Map.Entry<Pair<Integer, String>, String> entry : valueMap.entrySet()) {
            Pair<Integer, String> key = entry.getKey();
            sb.append(" ".repeat(key.getValue0() * 2)).append(key.getValue1()).append(": ").append(entry.getValue());
            if (i < valueMap.size() - 1 || !skipTrailing) {
                sb.append("\n");
            }
            i++;
        }
        return sb.toString();
    }

    @Override
    public @NotNull String toString() {
        return build();
    }

}
