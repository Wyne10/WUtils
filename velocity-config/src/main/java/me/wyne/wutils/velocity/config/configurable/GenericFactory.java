package me.wyne.wutils.velocity.config.configurable;

import me.wyne.wutils.velocity.config.YamlSection;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface GenericFactory<V> {

    @NotNull V create(@NotNull String key, @NotNull YamlSection config);

}
