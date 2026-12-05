package me.wyne.wutils.velocity.common.scheduler;

import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.scheduler.ScheduledTask;
import me.wyne.wutils.velocity.common.terminable.Terminable;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

/**
 * Convenience wrapper over Velocity's async scheduler returning {@link Terminable} handles.
 */
public final class VelocitySchedulers {

    private VelocitySchedulers() {}

    public static @NotNull Terminable runNow(@NotNull ProxyServer server, @NotNull Object plugin, @NotNull Runnable task) {
        ScheduledTask scheduled = server.getScheduler().buildTask(plugin, task).schedule();
        return scheduled::cancel;
    }

    public static @NotNull Terminable runLater(@NotNull ProxyServer server, @NotNull Object plugin, @NotNull Runnable task, long delay, @NotNull TimeUnit unit) {
        ScheduledTask scheduled = server.getScheduler().buildTask(plugin, task).delay(delay, unit).schedule();
        return scheduled::cancel;
    }

    public static @NotNull Terminable runRepeating(@NotNull ProxyServer server, @NotNull Object plugin, @NotNull Runnable task, long delay, long repeat, @NotNull TimeUnit unit) {
        ScheduledTask scheduled = server.getScheduler().buildTask(plugin, task)
                .delay(delay, unit)
                .repeat(repeat, unit)
                .schedule();
        return scheduled::cancel;
    }

}
