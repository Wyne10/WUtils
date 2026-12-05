package me.wyne.wutils.velocity.common.plugin;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.Marker;

/**
 * SLF4J {@link Logger} decorator gated by an explicit {@link LevelWrapper} threshold.
 * Mirrors WUtils' Paper {@code LoggerWrapper}: enabled {@code trace}/{@code debug} calls forward to
 * the underlying logger's {@code info} methods so Velocity's default INFO log config displays them.
 */
public class LoggerWrapper implements Logger {

    private final Logger logger;
    private final LevelWrapper threshold;

    public LoggerWrapper(@NotNull Logger logger, @NotNull LevelWrapper threshold) {
        this.logger = logger;
        this.threshold = threshold;
    }

    public boolean isEnabled(@NotNull LevelWrapper level) {
        return level.isAtLeastAsSevereAs(threshold);
    }

    @Override
    public @NotNull String getName() {
        return logger.getName();
    }

    @Override public boolean isTraceEnabled() { return isEnabled(LevelWrapper.TRACE); }
    @Override public void trace(String msg) { if (isTraceEnabled()) logger.info(msg); }
    @Override public void trace(String format, Object arg) { if (isTraceEnabled()) logger.info(format, arg); }
    @Override public void trace(String format, Object arg1, Object arg2) { if (isTraceEnabled()) logger.info(format, arg1, arg2); }
    @Override public void trace(String format, Object... arguments) { if (isTraceEnabled()) logger.info(format, arguments); }
    @Override public void trace(String msg, Throwable t) { if (isTraceEnabled()) logger.info(msg, t); }
    @Override public boolean isTraceEnabled(Marker marker) { return isTraceEnabled(); }
    @Override public void trace(Marker marker, String msg) { if (isTraceEnabled()) logger.info(marker, msg); }
    @Override public void trace(Marker marker, String format, Object arg) { if (isTraceEnabled()) logger.info(marker, format, arg); }
    @Override public void trace(Marker marker, String format, Object arg1, Object arg2) { if (isTraceEnabled()) logger.info(marker, format, arg1, arg2); }
    @Override public void trace(Marker marker, String format, Object... arguments) { if (isTraceEnabled()) logger.info(marker, format, arguments); }
    @Override public void trace(Marker marker, String msg, Throwable t) { if (isTraceEnabled()) logger.info(marker, msg, t); }

    @Override public boolean isDebugEnabled() { return isEnabled(LevelWrapper.DEBUG); }
    @Override public void debug(String msg) { if (isDebugEnabled()) logger.info(msg); }
    @Override public void debug(String format, Object arg) { if (isDebugEnabled()) logger.info(format, arg); }
    @Override public void debug(String format, Object arg1, Object arg2) { if (isDebugEnabled()) logger.info(format, arg1, arg2); }
    @Override public void debug(String format, Object... arguments) { if (isDebugEnabled()) logger.info(format, arguments); }
    @Override public void debug(String msg, Throwable t) { if (isDebugEnabled()) logger.info(msg, t); }
    @Override public boolean isDebugEnabled(Marker marker) { return isDebugEnabled(); }
    @Override public void debug(Marker marker, String msg) { if (isDebugEnabled()) logger.info(marker, msg); }
    @Override public void debug(Marker marker, String format, Object arg) { if (isDebugEnabled()) logger.info(marker, format, arg); }
    @Override public void debug(Marker marker, String format, Object arg1, Object arg2) { if (isDebugEnabled()) logger.info(marker, format, arg1, arg2); }
    @Override public void debug(Marker marker, String format, Object... arguments) { if (isDebugEnabled()) logger.info(marker, format, arguments); }
    @Override public void debug(Marker marker, String msg, Throwable t) { if (isDebugEnabled()) logger.info(marker, msg, t); }

    @Override public boolean isInfoEnabled() { return isEnabled(LevelWrapper.INFO); }
    @Override public void info(String msg) { if (isInfoEnabled()) logger.info(msg); }
    @Override public void info(String format, Object arg) { if (isInfoEnabled()) logger.info(format, arg); }
    @Override public void info(String format, Object arg1, Object arg2) { if (isInfoEnabled()) logger.info(format, arg1, arg2); }
    @Override public void info(String format, Object... arguments) { if (isInfoEnabled()) logger.info(format, arguments); }
    @Override public void info(String msg, Throwable t) { if (isInfoEnabled()) logger.info(msg, t); }
    @Override public boolean isInfoEnabled(Marker marker) { return isInfoEnabled(); }
    @Override public void info(Marker marker, String msg) { if (isInfoEnabled()) logger.info(marker, msg); }
    @Override public void info(Marker marker, String format, Object arg) { if (isInfoEnabled()) logger.info(marker, format, arg); }
    @Override public void info(Marker marker, String format, Object arg1, Object arg2) { if (isInfoEnabled()) logger.info(marker, format, arg1, arg2); }
    @Override public void info(Marker marker, String format, Object... arguments) { if (isInfoEnabled()) logger.info(marker, format, arguments); }
    @Override public void info(Marker marker, String msg, Throwable t) { if (isInfoEnabled()) logger.info(marker, msg, t); }

    @Override public boolean isWarnEnabled() { return isEnabled(LevelWrapper.WARN); }
    @Override public void warn(String msg) { if (isWarnEnabled()) logger.warn(msg); }
    @Override public void warn(String format, Object arg) { if (isWarnEnabled()) logger.warn(format, arg); }
    @Override public void warn(String format, Object arg1, Object arg2) { if (isWarnEnabled()) logger.warn(format, arg1, arg2); }
    @Override public void warn(String format, Object... arguments) { if (isWarnEnabled()) logger.warn(format, arguments); }
    @Override public void warn(String msg, Throwable t) { if (isWarnEnabled()) logger.warn(msg, t); }
    @Override public boolean isWarnEnabled(Marker marker) { return isWarnEnabled(); }
    @Override public void warn(Marker marker, String msg) { if (isWarnEnabled()) logger.warn(marker, msg); }
    @Override public void warn(Marker marker, String format, Object arg) { if (isWarnEnabled()) logger.warn(marker, format, arg); }
    @Override public void warn(Marker marker, String format, Object arg1, Object arg2) { if (isWarnEnabled()) logger.warn(marker, format, arg1, arg2); }
    @Override public void warn(Marker marker, String format, Object... arguments) { if (isWarnEnabled()) logger.warn(marker, format, arguments); }
    @Override public void warn(Marker marker, String msg, Throwable t) { if (isWarnEnabled()) logger.warn(marker, msg, t); }

    @Override public boolean isErrorEnabled() { return isEnabled(LevelWrapper.ERROR); }
    @Override public void error(String msg) { if (isErrorEnabled()) logger.error(msg); }
    @Override public void error(String format, Object arg) { if (isErrorEnabled()) logger.error(format, arg); }
    @Override public void error(String format, Object arg1, Object arg2) { if (isErrorEnabled()) logger.error(format, arg1, arg2); }
    @Override public void error(String format, Object... arguments) { if (isErrorEnabled()) logger.error(format, arguments); }
    @Override public void error(String msg, Throwable t) { if (isErrorEnabled()) logger.error(msg, t); }
    @Override public boolean isErrorEnabled(Marker marker) { return isErrorEnabled(); }
    @Override public void error(Marker marker, String msg) { if (isErrorEnabled()) logger.error(marker, msg); }
    @Override public void error(Marker marker, String format, Object arg) { if (isErrorEnabled()) logger.error(marker, format, arg); }
    @Override public void error(Marker marker, String format, Object arg1, Object arg2) { if (isErrorEnabled()) logger.error(marker, format, arg1, arg2); }
    @Override public void error(Marker marker, String format, Object... arguments) { if (isErrorEnabled()) logger.error(marker, format, arguments); }
    @Override public void error(Marker marker, String msg, Throwable t) { if (isErrorEnabled()) logger.error(marker, msg, t); }

}
