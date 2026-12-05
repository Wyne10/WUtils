package me.wyne.wutils.velocity.common.duration;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

public record TimeSpan(long duration, @NotNull Duration type) implements Duration {

    public long getMillis() {
        return type.getMillis(duration);
    }

    public long getTicks() {
        return type.getTicks(duration);
    }

    public long getUnit(@NotNull TimeUnit unit) {
        return unit.convert(getMillis(), TimeUnit.MILLISECONDS);
    }

    @Override
    public long getMillis(long duration) {
        return type.getMillis(duration);
    }

    @Override
    public @NotNull String toString() {
        if (type == Durations.Ticks) {
            return duration + "t";
        }
        long millis = getMillis();
        if (millis == 0) {
            return "0s";
        }
        long days = millis / 86_400_000L;
        millis %= 86_400_000L;
        long hours = millis / 3_600_000L;
        millis %= 3_600_000L;
        long minutes = millis / 60_000L;
        millis %= 60_000L;
        long seconds = millis / 1_000L;
        millis %= 1_000L;

        StringBuilder sb = new StringBuilder();
        if (days != 0) sb.append(days).append('d');
        if (hours != 0) sb.append(hours).append('h');
        if (minutes != 0) sb.append(minutes).append('m');
        if (seconds != 0) sb.append(seconds).append('s');
        if (millis != 0) sb.append(millis).append("ms");
        return sb.toString();
    }

}
