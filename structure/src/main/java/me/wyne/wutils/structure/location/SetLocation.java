package me.wyne.wutils.structure.location;

import me.wyne.wutils.common.config.ConfigUtils;
import me.wyne.wutils.config.ConfigEntry;
import me.wyne.wutils.config.configurable.ConfigBuilder;
import me.wyne.wutils.config.configurables.attribute.GenericFactory;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

/**
 * A location fixed to an explicit world coordinate; the {@link StructureLocation} used when
 * a config declares no dynamic selection strategy (no {@code range}, biome, or structure key).
 */
public record SetLocation(@NotNull Location location, @NotNull HeightMap heightMap) implements StructureLocation {

    public SetLocation(@NotNull Location location) {
        this(location, DEFAULT_HEIGHT_MAP);
    }

    @Override
    public @NotNull HeightMap getHeightMap() {
        return heightMap;
    }

    @Override
    public @NotNull Location getLocation() {
        return location;
    }

    @Override
    public @NotNull String toConfig(int depth, @NotNull ConfigEntry configEntry) {
        return new ConfigBuilder()
                .append(depth, "world", location.getWorld() != null ? location.getWorld().getName() : null)
                .append(depth, "location", location.toVector())
                .appendIfNotEqual(depth, "height-map", heightMap.name(), DEFAULT_HEIGHT_MAP.name())
                .buildNoTrail();
    }

    public static final class Factory implements GenericFactory<StructureLocation> {
        @Override
        public @NotNull StructureLocation create(@NotNull String key, @NotNull ConfigurationSection config) {
            var section = ConfigUtils.getConfigurationSection(config, key);
            var world = Bukkit.getWorld(section.getString("world", "world"));
            var vector = ConfigUtils.getVectorOrZero(section, "location");
            var heightMap = StructureLocation.parseHeightMap(section);
            return new SetLocation(new Location(world, vector.getX(), vector.getY(), vector.getZ()), heightMap);
        }
    }
}
