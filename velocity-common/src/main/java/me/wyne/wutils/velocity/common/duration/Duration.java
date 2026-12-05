package me.wyne.wutils.velocity.common.duration;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

public interface Duration {

    long getMillis(long duration);

    default long getTicks(long duration) {
        return getMillis(duration) / 50L;
    }

    default long getUnit(long duration, @NotNull TimeUnit unit) {
        return unit.convert(getMillis(duration), TimeUnit.MILLISECONDS);
    }

}
