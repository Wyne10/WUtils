package me.wyne.wutils.velocity.i18n.language.component;

import me.wyne.wutils.velocity.i18n.language.Language;
import me.wyne.wutils.velocity.i18n.language.interpretation.StringInterpreter;
import me.wyne.wutils.velocity.i18n.language.replacement.TextReplacement;
import org.jetbrains.annotations.NotNull;

public class LocalizedString {

    private final StringInterpreter interpreter;
    private final Language language;
    private final String path;
    private final String value;

    public LocalizedString(@NotNull StringInterpreter interpreter, @NotNull Language language, @NotNull String path, @NotNull String value) {
        this.interpreter = interpreter;
        this.language = language;
        this.path = path;
        this.value = value;
    }

    public @NotNull String get() {
        return value;
    }

    public @NotNull Language getLanguage() {
        return language;
    }

    public @NotNull String getPath() {
        return path;
    }

    public @NotNull LocalizedString replace(@NotNull TextReplacement... replacements) {
        String current = value;
        for (TextReplacement replacement : replacements) {
            current = replacement.replace(current);
        }
        return new LocalizedString(interpreter, language, path, current);
    }

    @Override
    public @NotNull String toString() {
        return value;
    }

}
