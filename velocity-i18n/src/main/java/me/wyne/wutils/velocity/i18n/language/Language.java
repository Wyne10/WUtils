package me.wyne.wutils.velocity.i18n.language;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Locale;
import java.util.Map;

public interface Language {

    @NotNull String getLanguageCode();

    @NotNull Locale getLocale();

    @NotNull File getLanguageFile();

    @NotNull LanguageStrings getStrings();

    @NotNull Map<@NotNull String, @NotNull String> getStringMap();

}
