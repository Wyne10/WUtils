package me.wyne.wutils.structure.location.condition;

import me.wyne.wutils.config.ConfigEntry;
import me.wyne.wutils.config.configurable.ConfigBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public record UnderBlockCondition(@NotNull Set<@NotNull Material> blocks, boolean invert) implements LocationCondition {
    @Override
    public @NotNull String toConfig(int depth, @NotNull ConfigEntry configEntry) {
        List<String> keys = blocks.stream()
                .map(block -> block.getKey().toString())
                .toList();
        return new ConfigBuilder()
                .appendCollection(depth, invert ? "is-not-under-block" : "is-under-block", keys)
                .buildNoTrail();
    }

    @Override
    public boolean isValid(@NotNull Location location) {
        return blocks.contains(location.clone().add(0, 1, 0).getBlock().getType()) != invert;
    }
}
