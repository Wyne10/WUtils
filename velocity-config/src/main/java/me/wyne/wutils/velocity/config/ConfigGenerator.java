package me.wyne.wutils.velocity.config;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import ru.vyarus.yaml.updater.YamlUpdater;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Generates the default YAML config from registered {@link ConfigSection}s and merges it into the
 * live config when {@code regenerate: true} is present.
 */
public class ConfigGenerator {

    private final Logger logger;
    private final File configFile;
    private final File defaultConfigFile;
    private final StringBuilder generatedText = new StringBuilder();

    public ConfigGenerator(@NotNull File configFile, @NotNull File defaultConfigFile, @NotNull Logger logger) {
        this.logger = logger;
        this.configFile = configFile;
        this.defaultConfigFile = defaultConfigFile;
    }

    public void writeConfigSection(@NotNull ConfigSection section) {
        generatedText.append(section.generateConfigSection());
    }

    public void writeConfigSections(@NotNull Set<@NotNull ConfigSection> sectionSet) {
        for (ConfigSection section : sectionSet) {
            writeConfigSection(section);
        }
    }

    public void copyDefaultConfig() {
        generatedText.setLength(0);
        try (BufferedReader reader = Files.newBufferedReader(defaultConfigFile.toPath(), StandardCharsets.UTF_8)) {
            reader.lines().skip(1).forEachOrdered(s -> {
                generatedText.append(s);
                generatedText.append("\n");
            });
        } catch (IOException e) {
            logger.error("An exception occurred trying to read default config file", e);
        }
    }

    public void generateConfig(boolean backup, @NotNull Map<@NotNull String, @NotNull String> replaceVars, @NotNull List<@NotNull String> deleteProps) {
        boolean generationRequested = YamlDocument.load(configFile).getBoolean("regenerate", false);

        try {
            File parent = defaultConfigFile.getParentFile();
            if (parent != null) {
                Files.createDirectories(parent.toPath());
            }
            Files.writeString(defaultConfigFile.toPath(), generatedText.toString(), StandardCharsets.UTF_8);
            logger.debug("Generated default WUtils config");
        } catch (IOException e) {
            logger.error("An exception occurred trying to write WUtils config", e);
        }

        if (!generationRequested) {
            return;
        }
        YamlUpdater.create(configFile, defaultConfigFile)
                .backup(backup)
                .backupDir(new File(configFile.getParentFile(), "backups"))
                .vars(replaceVars)
                .deleteProps(deleteProps)
                .update();
        logger.debug("Merged WUtils config");
    }

}
