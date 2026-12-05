package me.wyne.wutils.velocity.i18n.language.interpretation;

import me.wyne.wutils.velocity.i18n.language.validation.StringValidator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MiniMessageInterpreter implements ComponentInterpreter {

    private final StringValidator validator;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public MiniMessageInterpreter(@NotNull StringValidator validator) {
        this.validator = validator;
    }

    @Override
    public @NotNull StringValidator getValidator() {
        return validator;
    }

    @Override
    public @NotNull Component parse(@Nullable String raw, @NotNull String path) {
        return miniMessage.deserialize(validator.validate(raw, path));
    }

    @Override
    public @NotNull String toString(@NotNull Component component) {
        return miniMessage.serialize(component);
    }

}
