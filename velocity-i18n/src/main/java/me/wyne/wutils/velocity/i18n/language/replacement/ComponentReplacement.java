package me.wyne.wutils.velocity.i18n.language.replacement;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface ComponentReplacement {

    @NotNull Component replace(@NotNull Component component);

}
