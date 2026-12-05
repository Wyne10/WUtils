package me.wyne.wutils.velocity.common.duration;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Durations {

    public static final @NotNull Duration Millis = d -> d;
    public static final @NotNull Duration Ticks = d -> d * 50L;
    public static final @NotNull Duration Seconds = d -> d * 1_000L;
    public static final @NotNull Duration Minutes = d -> d * 60_000L;
    public static final @NotNull Duration Hours = d -> d * 3_600_000L;
    public static final @NotNull Duration Days = d -> d * 86_400_000L;

    public static final @NotNull Pattern DURATION_REGEX = Pattern.compile("(\\d+)(ms|[smhdt])?", Pattern.CASE_INSENSITIVE);
    public static final @NotNull Map<@NotNull String, @NotNull Duration> SYMBOL_TO_DURATION = Map.of(
            "ms", Millis,
            "s", Seconds,
            "m", Minutes,
            "h", Hours,
            "d", Days,
            "t", Ticks
    );

    private Durations() {}

    public static @Nullable Duration getDuration(@Nullable String symbol) {
        if (symbol == null || symbol.isBlank()) {
            return Ticks;
        }
        return SYMBOL_TO_DURATION.get(symbol.toLowerCase(Locale.ROOT));
    }

    public static @NotNull TimeSpan getTimeSpan(@NotNull String string) {
        return new TimeSpan(getMillis(string), Millis);
    }

    public static long getMillis(@NotNull String string) {
        Matcher matcher = DURATION_REGEX.matcher(string);
        long totalMillis = 0;
        boolean found = false;
        while (matcher.find()) {
            found = true;
            long amount = Math.abs(Long.parseLong(matcher.group(1)));
            Duration duration = getDuration(matcher.group(2));
            if (duration != null) {
                totalMillis += duration.getMillis(amount);
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Invalid duration: " + string);
        }
        return totalMillis;
    }

}
