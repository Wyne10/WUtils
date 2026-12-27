package me.wyne.wutils.structure.location;

import me.wyne.wutils.common.config.ConfigUtils;
import me.wyne.wutils.common.location.LocationUtils;
import me.wyne.wutils.common.range.BorderLocationRange;
import me.wyne.wutils.common.range.LocationRange;
import me.wyne.wutils.common.range.VectorRange;
import me.wyne.wutils.config.ConfigEntry;
import me.wyne.wutils.config.configurable.ConfigBuilder;
import me.wyne.wutils.config.configurables.attribute.GenericFactory;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A location drawn uniformly at random from {@code range}, optionally excluding a
 * sub-volume.
 *
 * <p><b>Sharp edge:</b> {@link #getLocation()} loops until it draws a point outside
 * {@code except}, so an {@code except} that covers the whole {@code range} hangs forever.</p>
 */
public record RandomLocation(@NotNull LocationRange range, @Nullable VectorRange except,
                             @NotNull HeightMap heightMap) implements StructureLocation {

    public RandomLocation(@NotNull LocationRange range, @Nullable VectorRange except) {
        this(range, except, DEFAULT_HEIGHT_MAP);
    }

    @Override
    public @NotNull HeightMap getHeightMap() {
        return heightMap;
    }

    @Override
    public @NotNull Location getLocation() {
        var random = range.getRandom();
        if (except != null) {
            while (except.contains(random)) {
                random = range.getRandom();
            }
        }
        return LocationUtils.of(range.getWorld(), random);
    }

    /**
     * Returns whether {@code location} falls within {@code range} and, if set, outside
     * {@code except}.
     */
    public boolean withinBounds(@NotNull Location location) {
        if (!range.contains(location))
            return false;
        return except == null || !except.contains(location.toVector());
    }

    @Override
    public @NotNull String toConfig(int depth, @NotNull ConfigEntry configEntry) {
        return new ConfigBuilder()
                .append(depth, "world", range.getWorld().getName())
                .append(depth, "range", range)
                .append(depth, "except", except)
                .appendIfNotEqual(depth, "height-map", heightMap.name(), DEFAULT_HEIGHT_MAP.name())
                .buildNoTrail();
    }

    public static final class Factory implements GenericFactory<StructureLocation> {
        @Override
        public @NotNull StructureLocation create(@NotNull String key, @NotNull ConfigurationSection config) {
            var section = ConfigUtils.getConfigurationSection(config, key);
            var world = Bukkit.getWorld(section.getString("world", "world"));
            var locationRange = BorderLocationRange.parseLocationRange(world, section.getString("range"));
            VectorRange except = null;
            if (section.contains("except")) {
                except = BorderLocationRange.parseVectorRange(world, section.getString("except"));
            }
            var heightMap = StructureLocation.parseHeightMap(section);
            return new RandomLocation(locationRange, except, heightMap);
        }
    }
}
