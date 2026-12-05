package me.wyne.wutils.velocity.common.plugin;

import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CompositeStep<T extends CompositeVelocityPlugin<T>> implements PluginStep<T> {

    private final Set<PluginStep<T>> steps = new LinkedHashSet<>();
    private final StepScope scope;
    private final int priority;

    @SafeVarargs
    public CompositeStep(@NotNull StepScope scope, int priority, @NotNull PluginStep<T>... steps) {
        this.scope = scope;
        this.priority = priority;
        this.steps.addAll(List.of(steps));
    }

    @SafeVarargs
    public CompositeStep(@NotNull PluginStep<T>... steps) {
        this.scope = PluginStep.super.getScope();
        this.priority = PluginStep.super.getPriority();
        this.steps.addAll(List.of(steps));
    }

    public void addStep(@NotNull PluginStep<T> step) {
        steps.add(step);
    }

    @SafeVarargs
    public final void addSteps(@NotNull PluginStep<T>... steps) {
        this.steps.addAll(List.of(steps));
    }

    public void before(@NotNull T plugin) {}

    public void after(@NotNull T plugin) {}

    @Override
    public final void run(@NotNull T plugin) {
        before(plugin);
        steps.stream()
                .sorted(Comparator.comparingInt(PluginStep::getPriority))
                .forEachOrdered(step -> step.run(plugin));
        after(plugin);
    }

    @Override
    public @NotNull StepScope getScope() {
        return scope;
    }

    @Override
    public int getPriority() {
        return priority;
    }

}
