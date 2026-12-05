package me.wyne.wutils.velocity.i18n.language;

import me.wyne.wutils.velocity.config.YamlSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class YamlLanguageStrings implements LanguageStrings {

    private final YamlSection section;

    public YamlLanguageStrings(@NotNull YamlSection section) {
        this.section = section;
    }

    @Override
    public boolean contains(@NotNull String path) {
        return section.contains(path);
    }

    @Override
    public boolean isList(@NotNull String path) {
        return section.isList(path);
    }

    @Override
    public @Nullable String getString(@NotNull String path) {
        return section.getString(path);
    }

    @Override
    public @NotNull List<@NotNull String> getStringList(@NotNull String path) {
        return section.getStringList(path);
    }

}
