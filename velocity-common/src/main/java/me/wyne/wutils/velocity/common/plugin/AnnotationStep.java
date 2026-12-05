package me.wyne.wutils.velocity.common.plugin;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public final class AnnotationStep<T extends CompositeVelocityPlugin<T>> implements PluginStep<T> {

    private final Method method;
    private final Step annotation;

    public AnnotationStep(@NotNull Method method) {
        this.method = method;
        this.method.setAccessible(true);
        this.annotation = method.getAnnotation(Step.class);
    }

    @Override
    public void run(@NotNull T plugin) {
        try {
            method.invoke(plugin);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Failed invoking @Step method " + method.getName(), e);
        }
    }

    @Override
    public @NotNull StepScope getScope() {
        return annotation != null ? annotation.scope() : StepScope.ENABLE;
    }

    @Override
    public int getPriority() {
        return annotation != null ? annotation.priority() : 0;
    }

}
