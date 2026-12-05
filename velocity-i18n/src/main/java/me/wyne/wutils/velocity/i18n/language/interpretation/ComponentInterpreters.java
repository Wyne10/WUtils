package me.wyne.wutils.velocity.i18n.language.interpretation;

import me.wyne.wutils.velocity.i18n.language.validation.StringValidator;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

public enum ComponentInterpreters {
    LEGACY(LegacyInterpreter::new),
    MINI_MESSAGE(MiniMessageInterpreter::new);

    private final Function<StringValidator, ComponentInterpreter> factory;

    ComponentInterpreters(Function<StringValidator, ComponentInterpreter> factory) {
        this.factory = factory;
    }

    public @NotNull ComponentInterpreter get(@NotNull StringValidator validator) {
        return factory.apply(validator);
    }

}
