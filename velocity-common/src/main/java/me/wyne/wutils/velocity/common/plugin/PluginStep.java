package me.wyne.wutils.velocity.common.plugin;

import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface PluginStep<T extends CompositeVelocityPlugin<T>> {

    void run(@NotNull T plugin);

    default @NotNull StepScope getScope() {
        if (getClass().isAnnotationPresent(Step.class)) {
            return getClass().getAnnotation(Step.class).scope();
        }
        return StepScope.ENABLE;
    }

    default int getPriority() {
        if (getClass().isAnnotationPresent(Step.class)) {
            return getClass().getAnnotation(Step.class).priority();
        }
        return 0;
    }

}
