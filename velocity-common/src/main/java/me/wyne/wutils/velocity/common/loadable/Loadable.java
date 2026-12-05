package me.wyne.wutils.velocity.common.loadable;

import me.wyne.wutils.velocity.config.YamlSection;
import org.jetbrains.annotations.NotNull;

public interface Loadable {

    void load(@NotNull YamlSection config);

    default @NotNull String getPath() {
        if (getClass().isAnnotationPresent(LoadableMeta.class)) {
            return getClass().getAnnotation(LoadableMeta.class).path();
        }
        return Loader.DEFAULT_PATH;
    }

    default int getPriority() {
        if (getClass().isAnnotationPresent(LoadableMeta.class)) {
            return getClass().getAnnotation(LoadableMeta.class).priority();
        }
        return 0;
    }

    default boolean isLate() {
        if (getClass().isAnnotationPresent(LoadableMeta.class)) {
            return getClass().getAnnotation(LoadableMeta.class).late();
        }
        return false;
    }

    default boolean persist() {
        if (getClass().isAnnotationPresent(LoadableMeta.class)) {
            return getClass().getAnnotation(LoadableMeta.class).persist();
        }
        return true;
    }

}
