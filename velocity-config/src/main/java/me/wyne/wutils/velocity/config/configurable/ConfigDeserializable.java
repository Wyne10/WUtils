package me.wyne.wutils.velocity.config.configurable;

import org.jetbrains.annotations.Nullable;

public interface ConfigDeserializable extends ConfigSerializable {

    void fromConfig(@Nullable Object configObject);

}
