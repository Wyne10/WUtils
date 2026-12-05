package me.wyne.wutils.velocity.i18n;

import com.velocitypowered.api.proxy.Player;
import me.wyne.wutils.velocity.i18n.language.Language;
import me.wyne.wutils.velocity.i18n.language.access.LocalizationAccessor;
import me.wyne.wutils.velocity.i18n.language.component.LocalizedComponent;
import me.wyne.wutils.velocity.i18n.language.component.LocalizedString;
import me.wyne.wutils.velocity.i18n.language.interpretation.ComponentInterpreter;
import me.wyne.wutils.velocity.i18n.language.interpretation.LegacyInterpreter;
import me.wyne.wutils.velocity.i18n.language.interpretation.StringInterpreter;
import me.wyne.wutils.velocity.i18n.language.replacement.TextReplacement;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Velocity-native internationalization registry matching WUtils' {@code I18n} API.
 */
public class I18n {

    public static @Nullable I18n global;

    private final Map<String, Language> languageMap = new LinkedHashMap<>();
    private final Map<String, LocalizationAccessor> accessorCache = new ConcurrentHashMap<>();
    private final Language defaultLanguage;
    private final StringInterpreter stringInterpreter;
    private final ComponentInterpreter componentInterpreter;
    private final boolean usePlayerLanguage;

    public I18n(
            @NotNull Map<@NotNull String, @NotNull Language> languageMap,
            @NotNull Language defaultLanguage,
            @NotNull StringInterpreter stringInterpreter,
            @NotNull ComponentInterpreter componentInterpreter,
            boolean usePlayerLanguage
    ) {
        this.languageMap.putAll(languageMap);
        this.defaultLanguage = defaultLanguage;
        this.stringInterpreter = stringInterpreter;
        this.componentInterpreter = componentInterpreter;
        this.usePlayerLanguage = usePlayerLanguage;
    }

    public @NotNull Map<@NotNull String, @NotNull Language> getLanguageMap() {
        return Collections.unmodifiableMap(languageMap);
    }

    public @NotNull Language getDefaultLanguage() {
        return defaultLanguage;
    }

    public @NotNull Language getLanguage(@Nullable Locale locale) {
        if (!usePlayerLanguage || locale == null) {
            return defaultLanguage;
        }
        String code = locale.getLanguage().toLowerCase(Locale.ROOT);
        if (code.isEmpty()) {
            return defaultLanguage;
        }
        return languageMap.getOrDefault(code, defaultLanguage);
    }

    public @NotNull StringInterpreter string() {
        return stringInterpreter;
    }

    public @NotNull ComponentInterpreter component() {
        return componentInterpreter;
    }

    public @NotNull LocalizationAccessor accessor(@NotNull String path) {
        return accessor((Locale) null, path);
    }

    public @NotNull LocalizationAccessor accessor(@Nullable Object localeContainer, @NotNull String path) {
        return accessor(toLocale(localeContainer), path);
    }

    public @NotNull LocalizationAccessor accessor(@Nullable Locale locale, @NotNull String path) {
        Language language = getLanguage(locale);
        String cacheKey = language.getLanguageCode() + ":" + path;
        return accessorCache.computeIfAbsent(cacheKey, k ->
                new LocalizationAccessor(path, language, stringInterpreter, componentInterpreter));
    }

    public static @Nullable Locale toLocale(@Nullable Object localeContainer) {
        if (localeContainer instanceof Locale locale) {
            return locale;
        }
        if (localeContainer instanceof Player player) {
            return player.getEffectiveLocale();
        }
        return null;
    }

    public static @NotNull String applyTextReplacements(@NotNull String string, @NotNull TextReplacement... replacements) {
        String result = string;
        for (TextReplacement replacement : replacements) {
            result = replacement.replace(result);
        }
        return result;
    }

    public static @NotNull Component reduceComponent(@NotNull Collection<@NotNull LocalizedComponent> components) {
        return components.stream()
                .map(LocalizedComponent::get)
                .reduce((a, b) -> a.append(Component.newline()).append(b))
                .orElse(Component.empty());
    }

    public static @NotNull String reduceString(@NotNull Collection<@NotNull LocalizedString> strings) {
        return strings.stream()
                .map(LocalizedString::get)
                .reduce((a, b) -> a + "\n" + b)
                .orElse("");
    }

    public static @NotNull String serializeLegacy(@NotNull Component component) {
        return LegacyInterpreter.SERIALIZER.serialize(component);
    }

    public static @NotNull String serializePlainText(@NotNull Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    public static @NotNull String serializeMiniMessage(@NotNull Component component) {
        return MiniMessage.miniMessage().serialize(component);
    }

    public static @NotNull String serializeGson(@NotNull Component component) {
        return GsonComponentSerializer.gson().serialize(component);
    }

}
