package me.wyne.wutils.velocity.i18n.language.interpretation;

import me.wyne.wutils.velocity.i18n.language.validation.StringValidator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface StringInterpreter {

    @NotNull StringValidator getValidator();

    @NotNull String parse(@Nullable String raw, @NotNull String path);

}
