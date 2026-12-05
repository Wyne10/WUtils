package me.wyne.wutils.velocity.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VelocityConfigTest {

    @SuppressWarnings("FieldMayBeFinal")
    static final class SampleSettings {
        @ConfigEntry(section = "auth.general", comment = "Session TTL in seconds")
        private long sessionSeconds = 3600L;

        @ConfigEntry(section = "auth.general")
        private String prefix = "BigAuth";

        @ConfigEntry(section = "auth.general")
        private List<String> allowedCommands = List.of("login", "register");
    }

    @Test
    void generatesMergesAndReloadsConfig(@TempDir Path tempDir) throws Exception {
        Path liveFile = tempDir.resolve("config.yml");
        Path defaultFile = tempDir.resolve("defaults/config.yml");
        Files.createDirectories(defaultFile.getParent());
        Files.writeString(liveFile, "regenerate: true\nlang: 'ru.yml'\n");
        Files.writeString(defaultFile, "regenerate: true\nlang: 'ru.yml'\n");

        Config config = new Config();
        SampleSettings settings = new SampleSettings();
        config.registerConfigObject(settings);
        config.setConfigGenerator(liveFile.toFile(), defaultFile.toFile());
        config.generateConfig();

        String generated = Files.readString(liveFile);
        assertFalse(generated.contains("regenerate:"), "regenerate flag should be removed");
        assertTrue(generated.contains("sessionSeconds: 3600"));

        Files.writeString(liveFile, """
                lang: 'ru.yml'
                auth:
                  sessionSeconds: 7200
                  prefix: 'CustomAuth'
                  allowedCommands:
                    - 'l'
                    - 'reg'
                """);

        YamlDocument doc = YamlDocument.load(liveFile);
        config.reloadConfig(doc);

        assertEquals(7200L, settings.sessionSeconds);
        assertEquals("CustomAuth", settings.prefix);
        assertEquals(List.of("l", "reg"), settings.allowedCommands);
    }

}
