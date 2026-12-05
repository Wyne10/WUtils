package me.wyne.wutils.velocity.i18n.language.replacement;

import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface TextReplacement {

    @NotNull String replace(@NotNull String string);

}
