package me.wyne.wutils.velocity.config;

import org.jetbrains.annotations.NotNull;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.representer.Representer;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Root YAML document backed by SnakeYAML with UTF-8 I/O and safe loading.
 */
public class YamlDocument extends YamlSection {

    public static final YamlDocument EMPTY = new YamlDocument();

    public YamlDocument() {
        super(new LinkedHashMap<>());
    }

    public YamlDocument(@NotNull Map<String, Object> data) {
        super(data);
    }

    public static @NotNull YamlDocument load(@NotNull File file) {
        if (!file.exists() || file.length() == 0) {
            return new YamlDocument();
        }
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            return load(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read YAML file: " + file, e);
        }
    }

    public static @NotNull YamlDocument load(@NotNull Path path) {
        return load(path.toFile());
    }

    public static @NotNull YamlDocument load(@NotNull InputStream stream) {
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return load(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read YAML stream", e);
        }
    }

    public static @NotNull YamlDocument load(@NotNull String yamlText) {
        return load(new StringReader(yamlText));
    }

    public static @NotNull YamlDocument load(@NotNull Reader reader) {
        Yaml yaml = createYaml();
        Object loaded = yaml.load(reader);
        if (loaded instanceof Map<?, ?> map) {
            return new YamlDocument(normalizeMap(map));
        }
        return new YamlDocument();
    }

    public void reloadFrom(@NotNull File file) {
        YamlDocument fresh = load(file);
        data.clear();
        data.putAll(fresh.data);
    }

    public void save(@NotNull File file) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            Files.createDirectories(parent.toPath());
        }
        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            createYaml().dump(data, writer);
        }
    }

    private static Yaml createYaml() {
        LoaderOptions loaderOptions = new LoaderOptions();
        DumperOptions dumperOptions = new DumperOptions();
        dumperOptions.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        dumperOptions.setIndent(2);
        dumperOptions.setPrettyFlow(true);
        Representer representer = new Representer(dumperOptions);
        return new Yaml(new SafeConstructor(loaderOptions), representer, dumperOptions, loaderOptions);
    }

    private static Map<String, Object> normalizeMap(Map<?, ?> source) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : source.entrySet()) {
            String key = String.valueOf(entry.getKey());
            result.put(key, normalizeValue(entry.getValue()));
        }
        return result;
    }

    private static Object normalizeValue(Object value) {
        if (value instanceof Map<?, ?> nestedMap) {
            return normalizeMap(nestedMap);
        }
        if (value instanceof List<?> list) {
            List<Object> normalized = new ArrayList<>(list.size());
            for (Object item : list) {
                normalized.add(normalizeValue(item));
            }
            return normalized;
        }
        return value;
    }

}
