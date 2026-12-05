package me.wyne.wutils.velocity.common.terminable;

import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface TerminableConsumer {

    @NotNull <T extends AutoCloseable> T bind(@NotNull T terminable);

    default @NotNull <T extends TerminableModule> T bindModule(@NotNull T module) {
        module.setup(this);
        return module;
    }

}
