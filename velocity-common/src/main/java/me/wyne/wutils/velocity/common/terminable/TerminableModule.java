package me.wyne.wutils.velocity.common.terminable;

import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface TerminableModule {

    void setup(@NotNull TerminableConsumer consumer);

    default void bindModuleWith(@NotNull TerminableConsumer consumer) {
        consumer.bindModule(this);
    }

}
