package me.wyne.wutils.velocity.i18n.language;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface LanguageStrings {

    boolean contains(@NotNull String path);

    boolean isList(@NotNull String path);

    @Nullable String getString(@NotNull String path);

    @NotNull List<@NotNull String> getStringList(@NotNull String path);

}
