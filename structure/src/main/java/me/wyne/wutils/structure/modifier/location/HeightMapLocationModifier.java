package me.wyne.wutils.structure.modifier.location;

import com.google.common.base.Preconditions;
import me.wyne.wutils.common.config.ConfigUtils;
import me.wyne.wutils.config.ConfigEntry;
import me.wyne.wutils.config.configurable.ConfigBuilder;
import me.wyne.wutils.config.configurables.attribute.AttributeFactory;
import me.wyne.wutils.config.configurables.attribute.ConfigurableAttribute;
import me.wyne.wutils.structure.modifier.LocationModifier;
import me.wyne.wutils.structure.modifier.StructureModifier;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public class HeightMapLocationModifier extends ConfigurableAttribute<HeightMap> implements LocationModifier {

    public HeightMapLocationModifier(@NotNull String key, @NotNull HeightMap value) {
        super(key, value);
    }

    public HeightMapLocationModifier(@NotNull HeightMap value) {
        super(StructureModifier.LOCATION_HEIGHT_MAP.getKey(), value);
    }

    @Override
    public @NotNull Location apply(@NotNull Location location) {
        return location.clone().toHighestLocation(getValue()).add(0, 1, 0);
    }

    @Override
    public @NotNull String toConfig(int depth, @NotNull ConfigEntry configEntry) {
        return new ConfigBuilder().append(depth, getKey(), getValue().name()).buildNoSpace();
    }

    public static final class Factory implements AttributeFactory<HeightMapLocationModifier> {
        @Override
        public @NotNull HeightMapLocationModifier create(@NotNull String key, @NotNull ConfigurationSection config) {
            var name = config.getString(key, HeightMap.OCEAN_FLOOR.name());
            var heightMap = ConfigUtils.getByName(name, HeightMap.class);
            Preconditions.checkNotNull(heightMap, "Invalid height map '" + name + "' at " + ConfigUtils.getPath(config, key));
            return new HeightMapLocationModifier(key, heightMap);
        }
    }
}
