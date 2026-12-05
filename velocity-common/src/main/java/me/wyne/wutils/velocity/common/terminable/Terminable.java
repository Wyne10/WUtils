package me.wyne.wutils.velocity.common.terminable;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@FunctionalInterface
public interface Terminable extends AutoCloseable {

    Terminable EMPTY = () -> {};

    @Override
    void close() throws Exception;

    default boolean isClosed() {
        return false;
    }

    default @Nullable Exception closeSilently() {
        try {
            close();
            return null;
        } catch (Exception e) {
            return e;
        }
    }

    default void closeAndReportException() {
        try {
            close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    default void bindWith(@NotNull TerminableConsumer consumer) {
        consumer.bind(this);
    }

}
