package me.wyne.wutils.velocity.common.plugin;

import org.jetbrains.annotations.NotNull;

public final class VelocityPluginReloadEvent {

    private final CompositeVelocityPlugin<?> plugin;

    public VelocityPluginReloadEvent(@NotNull CompositeVelocityPlugin<?> plugin) {
        this.plugin = plugin;
    }

    public @NotNull CompositeVelocityPlugin<?> getPlugin() {
        return plugin;
    }

}
