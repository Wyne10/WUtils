package me.wyne.wutils.velocity.config.configurable;

import me.wyne.wutils.velocity.config.ConfigEntry;
import org.jetbrains.annotations.NotNull;

public interface ConfigSerializable {

    @NotNull String toConfig(@NotNull ConfigEntry configEntry);

}
