package me.wyne.wutils.velocity.i18n.language.replacement;

import me.wyne.wutils.velocity.i18n.I18n;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds {@link TextReplacement}s substituting {@code <key>} placeholders in raw language strings.
 */
public final class Placeholder {

    private Placeholder() {}

    public static <T> @NotNull TextReplacement replace(@NotNull String key, @NotNull T value) {
        return replace(key, String.valueOf(value));
    }

    public static @NotNull TextReplacement replace(@NotNull String key, @NotNull String value) {
        String literal = "<" + key + ">";
        return string -> string.replace(literal, value);
    }

    public static @NotNull TextReplacement replace(@NotNull String key, @NotNull Component value) {
        String serialized = I18n.global != null
                ? I18n.global.component().toString(value)
                : MiniMessage.miniMessage().serialize(value);
        return replace(key, serialized);
    }

    public static @NotNull TextReplacement plainText(@NotNull String key, @NotNull Component value) {
        return replace(key, PlainTextComponentSerializer.plainText().serialize(value));
    }

    public static @NotNull TextReplacement regex(@NotNull String regex, @NotNull String value) {
        Pattern pattern = Pattern.compile(regex);
        return string -> pattern.matcher(string).replaceAll(Matcher.quoteReplacement(value));
    }

}
