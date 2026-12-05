package me.wyne.wutils.velocity.i18n.language.access;

import me.wyne.wutils.velocity.i18n.I18n;
import me.wyne.wutils.velocity.i18n.language.Language;
import me.wyne.wutils.velocity.i18n.language.component.LocalizedComponent;
import me.wyne.wutils.velocity.i18n.language.component.LocalizedString;
import me.wyne.wutils.velocity.i18n.language.interpretation.ComponentInterpreter;
import me.wyne.wutils.velocity.i18n.language.interpretation.StringInterpreter;
import me.wyne.wutils.velocity.i18n.language.replacement.TextReplacement;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class LocalizationAccessor {

    private final String path;
    private final Language language;
    private final StringInterpreter stringInterpreter;
    private final ComponentInterpreter componentInterpreter;

    public LocalizationAccessor(
            @NotNull String path,
            @NotNull Language language,
            @NotNull StringInterpreter stringInterpreter,
            @NotNull ComponentInterpreter componentInterpreter
    ) {
        this.path = path;
        this.language = language;
        this.stringInterpreter = stringInterpreter;
        this.componentInterpreter = componentInterpreter;
    }

    public @NotNull String path() {
        return path;
    }

    public @NotNull Language language() {
        return language;
    }

    public boolean contains() {
        return language.getStrings().contains(path);
    }

    public @NotNull LocalizedString getString(@NotNull TextReplacement... replacements) {
        String raw;
        if (language.getStrings().isList(path)) {
            raw = String.join("\n", language.getStrings().getStringList(path));
        } else {
            raw = language.getStrings().getString(path);
        }
        String parsed = stringInterpreter.parse(raw, path);
        String replaced = I18n.applyTextReplacements(parsed, replacements);
        return new LocalizedString(stringInterpreter, language, path, replaced);
    }

    public @NotNull List<@NotNull LocalizedString> getStringList(@NotNull TextReplacement... replacements) {
        List<String> lines = language.getStrings().isList(path)
                ? language.getStrings().getStringList(path)
                : List.of(stringInterpreter.parse(language.getStrings().getString(path), path));
        List<LocalizedString> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            String replaced = I18n.applyTextReplacements(stringInterpreter.parse(line, path), replacements);
            result.add(new LocalizedString(stringInterpreter, language, path, replaced));
        }
        return result;
    }

    public @NotNull LocalizedComponent getComponent(@NotNull TextReplacement... replacements) {
        if (language.getStrings().isList(path)) {
            List<LocalizedComponent> list = getComponentList(replacements);
            Component joined = I18n.reduceComponent(list);
            return new LocalizedComponent(componentInterpreter, language, path, joined);
        }
        String raw = language.getStrings().getString(path);
        String validated = componentInterpreter.getValidator().validate(raw, path);
        String replaced = I18n.applyTextReplacements(validated, replacements);
        Component component = componentInterpreter.parse(replaced, path);
        return new LocalizedComponent(componentInterpreter, language, path, component);
    }

    public @NotNull List<@NotNull LocalizedComponent> getComponentList(@NotNull TextReplacement... replacements) {
        List<String> lines = language.getStrings().isList(path)
                ? language.getStrings().getStringList(path)
                : List.of(componentInterpreter.getValidator().validate(language.getStrings().getString(path), path));
        List<LocalizedComponent> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            String replaced = I18n.applyTextReplacements(componentInterpreter.getValidator().validate(line, path), replacements);
            result.add(new LocalizedComponent(componentInterpreter, language, path, componentInterpreter.parse(replaced, path)));
        }
        return result;
    }

    public @NotNull LocalizationAccessor withLanguage(@NotNull Language newLanguage) {
        return new LocalizationAccessor(path, newLanguage, stringInterpreter, componentInterpreter);
    }

}
