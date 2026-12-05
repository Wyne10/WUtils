package me.wyne.wutils.velocity.config;

import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * A single top-level section of the generated config, holding its fields grouped by sub-section.
 */
public class ConfigSection {

    private final String section;
    private final Map<String, Set<ConfigField>> fields = new LinkedHashMap<>();

    public ConfigSection(@NotNull String section) {
        this.section = section;
    }

    public ConfigSection(@NotNull String section, @NotNull Map<@NotNull String, @NotNull Set<@NotNull ConfigField>> fields) {
        this(section);
        this.fields.putAll(fields);
    }

    public void addField(@NotNull String subSection, @NotNull ConfigField field) {
        fields.computeIfAbsent(subSection, k -> new LinkedHashSet<>()).add(field);
    }

    public @NotNull String generateConfigSection() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append(section.replaceAll(" ", "").toLowerCase()).append(":\n");

        int i = 0;
        for (String subSection : fields.keySet()) {
            sb.append(generateSubSection(subSection));
            if (i < fields.size() - 1) {
                sb.append("\n");
            }
            i++;
        }
        return sb.toString();
    }

    private @NotNull String generateSubSection(@NotNull String subSection) {
        StringBuilder sb = new StringBuilder();
        if (!subSection.isEmpty()) {
            sb.append("  ### ").append(subSection).append("\n");
        }
        for (ConfigField configField : fields.get(subSection)) {
            sb.append(configField.generateConfigLine());
            if (sb.charAt(sb.length() - 1) != '\n') {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

}
