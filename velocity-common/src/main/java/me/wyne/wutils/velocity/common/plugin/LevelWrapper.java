package me.wyne.wutils.velocity.common.plugin;

/**
 * Mirrors WUtils' {@code LevelWrapper} ordering without requiring log4j at runtime.
 */
public enum LevelWrapper {
    OFF(0),
    FATAL(100),
    ERROR(200),
    WARN(300),
    INFO(400),
    DEBUG(500),
    TRACE(600),
    ALL(Integer.MAX_VALUE);

    private final int intLevel;

    LevelWrapper(int intLevel) {
        this.intLevel = intLevel;
    }

    public boolean isAtLeastAsSevereAs(LevelWrapper threshold) {
        return this.intLevel <= threshold.intLevel;
    }

}
