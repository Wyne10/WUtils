package me.wyne.wutils.velocity.config.configurable;

import me.wyne.wutils.velocity.config.ConfigEntry;
import org.jetbrains.annotations.NotNull;

public interface CompositeConfigSerializable extends ConfigSerializable {

    @NotNull String toConfig(int depth, @NotNull ConfigEntry configEntry);

    @Override
    default @NotNull String toConfig(@NotNull ConfigEntry configEntry) {
        return toConfig(ConfigBuilder.DEFAULT_DEPTH, configEntry);
    }

}
