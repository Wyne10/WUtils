package me.wyne.wutils.velocity.i18n.language.validation;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EmptyValidator implements StringValidator {

    @Override
    public @NotNull String validate(@Nullable String value, @NotNull String path) {
        return value != null ? value : path;
    }

}
