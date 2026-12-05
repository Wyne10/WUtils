package me.wyne.wutils.velocity.config;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Platform-independent YAML configuration section backed by a nested {@link Map}.
 * Supports dotted key lookup ({@code "a.b.c"}) mirroring Bukkit's {@code ConfigurationSection}.
 */
public class YamlSection {

    protected final Map<String, Object> data;

    public YamlSection() {
        this(new LinkedHashMap<>());
    }

    public YamlSection(@NotNull Map<String, Object> data) {
        this.data = data;
    }

    public @NotNull Map<String, Object> asMap() {
        return Collections.unmodifiableMap(data);
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public boolean contains(@NotNull String path) {
        return get(path) != null;
    }

    public @Nullable Object get(@NotNull String path) {
        if (path.isEmpty()) {
            return data;
        }
        String[] parts = path.split("\\.");
        Object current = data;
        for (String part : parts) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(part);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    @SuppressWarnings("unchecked")
    public void set(@NotNull String path, @Nullable Object value) {
        String[] parts = path.split("\\.");
        Map<String, Object> current = data;
        for (int i = 0; i < parts.length - 1; i++) {
            Object next = current.get(parts[i]);
            if (next instanceof Map<?, ?> nextMap) {
                current = (Map<String, Object>) nextMap;
            } else {
                Map<String, Object> created = new LinkedHashMap<>();
                current.put(parts[i], created);
                current = created;
            }
        }
        String lastKey = parts[parts.length - 1];
        if (value == null) {
            current.remove(lastKey);
        } else if (value instanceof YamlSection section) {
            current.put(lastKey, new LinkedHashMap<>(section.data));
        } else {
            current.put(lastKey, value);
        }
    }

    public boolean isString(@NotNull String path) {
        return get(path) instanceof String;
    }

    public boolean isList(@NotNull String path) {
        return get(path) instanceof List<?>;
    }

    public boolean isSection(@NotNull String path) {
        return get(path) instanceof Map<?, ?>;
    }

    public @Nullable String getString(@NotNull String path) {
        return getString(path, null);
    }

    public String getString(@NotNull String path, @Nullable String def) {
        Object value = get(path);
        if (value == null) {
            return def;
        }
        return String.valueOf(value);
    }

    public int getInt(@NotNull String path) {
        return getInt(path, 0);
    }

    public int getInt(@NotNull String path, int def) {
        Object value = get(path);
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String str) {
            try {
                return Integer.parseInt(str.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return def;
    }

    public long getLong(@NotNull String path) {
        return getLong(path, 0L);
    }

    public long getLong(@NotNull String path, long def) {
        Object value = get(path);
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String str) {
            try {
                return Long.parseLong(str.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return def;
    }

    public double getDouble(@NotNull String path) {
        return getDouble(path, 0.0D);
    }

    public double getDouble(@NotNull String path, double def) {
        Object value = get(path);
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String str) {
            try {
                return Double.parseDouble(str.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return def;
    }

    public float getFloat(@NotNull String path, float def) {
        return (float) getDouble(path, def);
    }

    public boolean getBoolean(@NotNull String path) {
        return getBoolean(path, false);
    }

    public boolean getBoolean(@NotNull String path, boolean def) {
        Object value = get(path);
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof String str) {
            if ("true".equalsIgnoreCase(str.trim())) {
                return true;
            }
            if ("false".equalsIgnoreCase(str.trim())) {
                return false;
            }
        }
        return def;
    }

    public @NotNull List<String> getStringList(@NotNull String path) {
        Object value = get(path);
        if (!(value instanceof List<?> list)) {
            return new ArrayList<>();
        }
        List<String> result = new ArrayList<>(list.size());
        for (Object item : list) {
            if (item != null) {
                result.add(String.valueOf(item));
            }
        }
        return result;
    }

    public @NotNull List<?> getList(@NotNull String path) {
        Object value = get(path);
        if (value instanceof List<?> list) {
            return new ArrayList<>(list);
        }
        return new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public @Nullable YamlSection getSection(@NotNull String path) {
        Object value = get(path);
        if (value instanceof Map<?, ?> map) {
            return new YamlSection((Map<String, Object>) map);
        }
        return null;
    }

    public @NotNull YamlSection getSectionOrSelf(@NotNull String path) {
        YamlSection section = getSection(path);
        return section != null ? section : this;
    }

    public @NotNull Set<String> getKeys(boolean deep) {
        Set<String> keys = new LinkedHashSet<>();
        collectKeys("", data, keys, deep);
        return keys;
    }

    private void collectKeys(String prefix, Map<?, ?> map, Set<String> keys, boolean deep) {
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = String.valueOf(entry.getKey());
            String fullKey = prefix.isEmpty() ? key : prefix + "." + key;
            keys.add(fullKey);
            if (deep && entry.getValue() instanceof Map<?, ?> nested) {
                collectKeys(fullKey, nested, keys, true);
            }
        }
    }

}
