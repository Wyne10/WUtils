package me.wyne.wutils.velocity.i18n.language.interpretation;

import me.wyne.wutils.velocity.i18n.language.validation.StringValidator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LegacyInterpreter implements ComponentInterpreter {

    public static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    public static final LegacyComponentSerializer SECTION_SERIALIZER = LegacyComponentSerializer.builder()
            .character('\u00A7')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private final StringValidator validator;

    public LegacyInterpreter(@NotNull StringValidator validator) {
        this.validator = validator;
    }

    @Override
    public @NotNull StringValidator getValidator() {
        return validator;
    }

    @Override
    public @NotNull Component parse(@Nullable String raw, @NotNull String path) {
        return SERIALIZER.deserialize(validator.validate(raw, path));
    }

    @Override
    public @NotNull String toString(@NotNull Component component) {
        return SERIALIZER.serialize(component);
    }

}
