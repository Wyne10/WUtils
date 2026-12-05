package me.wyne.wutils.velocity.i18n.language.component;

import me.wyne.wutils.velocity.i18n.I18n;
import me.wyne.wutils.velocity.i18n.language.Language;
import me.wyne.wutils.velocity.i18n.language.interpretation.ComponentInterpreter;
import me.wyne.wutils.velocity.i18n.language.replacement.ComponentReplacement;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.jetbrains.annotations.NotNull;

/**
 * Velocity-native localized Adventure {@link Component} with direct {@link Audience} sending.
 */
public class LocalizedComponent implements ComponentLike {

    private final ComponentInterpreter interpreter;
    private final Language language;
    private final String path;
    private final Component component;

    public LocalizedComponent(@NotNull ComponentInterpreter interpreter, @NotNull Language language, @NotNull String path, @NotNull Component component) {
        this.interpreter = interpreter;
        this.language = language;
        this.path = path;
        this.component = component;
    }

    public void sendMessage(@NotNull Audience audience) {
        audience.sendMessage(component);
    }

    public void sendActionBar(@NotNull Audience audience) {
        audience.sendActionBar(component);
    }

    public @NotNull Component get() {
        return component;
    }

    @Override
    public @NotNull Component asComponent() {
        return component;
    }

    public @NotNull Language getLanguage() {
        return language;
    }

    public @NotNull String getPath() {
        return path;
    }

    public @NotNull String legacy() {
        return I18n.serializeLegacy(component);
    }

    public @NotNull String plainText() {
        return I18n.serializePlainText(component);
    }

    public @NotNull String miniMessage() {
        return I18n.serializeMiniMessage(component);
    }

    public @NotNull String gson() {
        return I18n.serializeGson(component);
    }

    public @NotNull LocalizedComponent replace(@NotNull ComponentReplacement... replacements) {
        Component current = component;
        for (ComponentReplacement replacement : replacements) {
            current = replacement.replace(current);
        }
        return new LocalizedComponent(interpreter, language, path, current);
    }

    @Override
    public @NotNull String toString() {
        return interpreter.toString(component);
    }

}
