package me.wyne.wutils.velocity.i18n.language;

import me.wyne.wutils.velocity.config.YamlDocument;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import ru.vyarus.yaml.updater.YamlUpdater;
import ru.vyarus.yaml.updater.report.UpdateReport;

import java.io.File;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class YamlLanguage implements Language {

    private final Logger logger;
    private final String languageCode;
    private final Locale locale;
    private final File languageFile;
    private final LanguageStrings strings;
    private final Map<String, String> stringMap = new HashMap<>();

    public YamlLanguage(@NotNull File languageFile, @NotNull Logger logger) {
        this(null, languageFile, logger);
    }

    public YamlLanguage(@Nullable Language defaultLanguage, @NotNull File languageFile, @NotNull Logger logger) {
        this.logger = logger;
        mergeDefaultStrings(defaultLanguage, languageFile);
        this.languageCode = stripExtension(languageFile.getName());
        this.locale = Locale.forLanguageTag(languageCode.replace('_', '-'));
        this.languageFile = languageFile;
        YamlDocument doc = YamlDocument.load(languageFile);
        this.strings = new YamlLanguageStrings(doc);
        for (String key : doc.getKeys(true)) {
            if (doc.isString(key)) {
                stringMap.put(key, doc.getString(key));
            }
        }
    }

    private void mergeDefaultStrings(@Nullable Language defaultLanguage, @NotNull File languageFile) {
        if (defaultLanguage == null || defaultLanguage.getLanguageFile().length() == 0) {
            return;
        }
        UpdateReport report = YamlUpdater.create(languageFile, defaultLanguage.getLanguageFile())
                .backup(false)
                .update();
        if (report.isConfigChanged()) {
            logger.debug("Merged missing strings into {}", languageFile.getName());
        }
    }

    public static @NotNull String stripExtension(@NotNull String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot == -1 ? fileName : fileName.substring(0, dot);
    }

    @Override
    public @NotNull String getLanguageCode() {
        return languageCode;
    }

    @Override
    public @NotNull Locale getLocale() {
        return locale;
    }

    @Override
    public @NotNull File getLanguageFile() {
        return languageFile;
    }

    @Override
    public @NotNull LanguageStrings getStrings() {
        return strings;
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getStringMap() {
        return stringMap;
    }

}
