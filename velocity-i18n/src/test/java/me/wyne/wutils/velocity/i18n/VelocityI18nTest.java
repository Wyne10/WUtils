package me.wyne.wutils.velocity.i18n;

import me.wyne.wutils.velocity.config.YamlDocument;
import me.wyne.wutils.velocity.i18n.language.interpretation.ComponentInterpreters;
import me.wyne.wutils.velocity.i18n.language.replacement.Placeholder;
import me.wyne.wutils.velocity.i18n.language.validation.EmptyValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class VelocityI18nTest {

    @Test
    void loadsPerLocaleAndReplacesPlaceholders(@TempDir Path tempDir) throws Exception {
        Path langDir = tempDir.resolve("lang");
        Files.createDirectories(langDir);
        Files.writeString(langDir.resolve("ru.yml"), "welcome: '<green>Привет, <player>!'\n");
        Files.writeString(langDir.resolve("en.yml"), "welcome: '<green>Hello, <player>!'\n");

        YamlDocument cfg = YamlDocument.load("lang: 'ru.yml'\n");
        I18n i18n = new VelocityI18nBuilder(tempDir, getClass().getClassLoader(), cfg)
                .setComponentInterpreter(ComponentInterpreters.MINI_MESSAGE.get(new EmptyValidator()))
                .setUsePlayerLanguage(true)
                .build();

        assertEquals("Привет, Steve!", i18n.accessor(Locale.forLanguageTag("ru"), "welcome")
                .getComponent(Placeholder.replace("player", "Steve")).plainText());
        assertEquals("Hello, Steve!", i18n.accessor(Locale.ENGLISH, "welcome")
                .getComponent(Placeholder.replace("player", "Steve")).plainText());
        assertEquals("Привет, Steve!", i18n.accessor(Locale.FRENCH, "welcome")
                .getComponent(Placeholder.replace("player", "Steve")).plainText());
    }

}
