package me.wyne.wutils.velocity.common.duration;

import me.wyne.wutils.velocity.config.ConfigEntry;
import me.wyne.wutils.velocity.config.configurable.ConfigDeserializable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * {@link ConfigDeserializable} wrapper for human-readable durations such as {@code "60s"}, {@code "12h"}, {@code "5m"}.
 */
public class TimeSpanConfigurable implements ConfigDeserializable {

    private TimeSpan timeSpan;

    public TimeSpanConfigurable(@NotNull String defaultDuration) {
        this.timeSpan = Durations.getTimeSpan(defaultDuration);
    }

    public TimeSpanConfigurable(@NotNull TimeSpan timeSpan) {
        this.timeSpan = timeSpan;
    }

    public @NotNull TimeSpan getTimeSpan() {
        return timeSpan;
    }

    public long getMillis() {
        return timeSpan.getMillis();
    }

    @Override
    public @NotNull String toConfig(@NotNull ConfigEntry configEntry) {
        return "'" + timeSpan.toString() + "'";
    }

    @Override
    public void fromConfig(@Nullable Object configObject) {
        if (configObject == null) {
            return;
        }
        this.timeSpan = Durations.getTimeSpan(String.valueOf(configObject));
    }

}
