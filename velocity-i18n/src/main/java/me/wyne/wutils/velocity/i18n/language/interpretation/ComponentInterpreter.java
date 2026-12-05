package me.wyne.wutils.velocity.i18n.language.interpretation;

import me.wyne.wutils.velocity.i18n.language.validation.StringValidator;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ComponentInterpreter {

    @NotNull StringValidator getValidator();

    @NotNull Component parse(@Nullable String raw, @NotNull String path);

    @NotNull String toString(@NotNull Component component);

}
