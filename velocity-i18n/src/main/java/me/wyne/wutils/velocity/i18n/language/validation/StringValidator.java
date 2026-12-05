package me.wyne.wutils.velocity.i18n.language.validation;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@FunctionalInterface
public interface StringValidator {

    @NotNull String validate(@Nullable String value, @NotNull String path);

}
