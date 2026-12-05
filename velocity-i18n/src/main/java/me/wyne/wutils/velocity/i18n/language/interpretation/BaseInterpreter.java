package me.wyne.wutils.velocity.i18n.language.interpretation;

import me.wyne.wutils.velocity.i18n.language.validation.StringValidator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BaseInterpreter implements StringInterpreter {

    private final StringValidator validator;

    public BaseInterpreter(@NotNull StringValidator validator) {
        this.validator = validator;
    }

    @Override
    public @NotNull StringValidator getValidator() {
        return validator;
    }

    @Override
    public @NotNull String parse(@Nullable String raw, @NotNull String path) {
        return validator.validate(raw, path);
    }

}
