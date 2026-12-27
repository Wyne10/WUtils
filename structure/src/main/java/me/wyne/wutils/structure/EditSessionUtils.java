package me.wyne.wutils.structure;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.EditSessionBuilder;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.math.convolution.HeightMap;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Factory helpers for WorldEdit objects that transparently opt into FastAsyncWorldEdit fast paths
 * when FAWE is present on the runtime classpath, while remaining source- and binary-compatible
 * with vanilla WorldEdit 7.2.
 */
public final class EditSessionUtils {

    private static final @Nullable MethodHandle CHANGE_SET_NULL = findBuilderMethod("changeSetNull", MethodType.methodType(EditSessionBuilder.class));
    private static final @Nullable MethodHandle FAST_MODE = findBuilderMethod("fastMode", MethodType.methodType(EditSessionBuilder.class, Boolean.class));
    private static final @Nullable MethodHandle CHECK_MEMORY = findBuilderMethod("checkMemory", MethodType.methodType(EditSessionBuilder.class, Boolean.class));
    private static final @Nullable MethodHandle HEIGHT_MAP_DATA_CTOR = findHeightMapDataCtor();

    private EditSessionUtils() {
    }

    /**
     * Opens an {@link EditSession} for programmatic structure operations that do not need player
     * undo history. On FastAsyncWorldEdit this disables disk-backed history ({@code changeSetNull}),
     * enables fast placement ({@code fastMode(true)}), and skips memory-limit checks; on vanilla
     * WorldEdit it delegates to {@link WorldEdit#newEditSession(World)}.
     */
    public static @NotNull EditSession newUnloggedSession(@NotNull World world) {
        if (CHANGE_SET_NULL == null && FAST_MODE == null) {
            return WorldEdit.getInstance().newEditSession(world);
        }
        var builder = WorldEdit.getInstance().newEditSessionBuilder().world(world);
        try {
            if (CHANGE_SET_NULL != null) {
                builder = (EditSessionBuilder) CHANGE_SET_NULL.invokeExact(builder);
            }
            if (FAST_MODE != null) {
                builder = (EditSessionBuilder) FAST_MODE.invokeExact(builder, Boolean.TRUE);
            }
            if (CHECK_MEMORY != null) {
                builder = (EditSessionBuilder) CHECK_MEMORY.invokeExact(builder, Boolean.FALSE);
            }
        } catch (Throwable ignored) {
            return WorldEdit.getInstance().newEditSession(world);
        }
        return builder.build();
    }

    /**
     * Builds a {@link HeightMap} reusing already-sampled column heights on FastAsyncWorldEdit
     * (avoiding a duplicate full-region {@code getHighestTerrainBlock} pass), falling back to the
     * standard WorldEdit {@link HeightMap#HeightMap(EditSession, Region, Mask)} constructor.
     */
    public static @NotNull HeightMap newHeightMap(@NotNull EditSession editSession, @NotNull Region region,
                                                  @Nullable Mask mask, int @NotNull [] precomputedHeights) {
        if (HEIGHT_MAP_DATA_CTOR != null) {
            try {
                return (HeightMap) HEIGHT_MAP_DATA_CTOR.invokeExact(editSession, region, precomputedHeights, false);
            } catch (Throwable ignored) {
                // Fall back to standard WorldEdit constructor below.
            }
        }
        return new HeightMap(editSession, region, mask);
    }

    private static @Nullable MethodHandle findBuilderMethod(@NotNull String name, @NotNull MethodType type) {
        try {
            return MethodHandles.publicLookup().findVirtual(EditSessionBuilder.class, name, type);
        } catch (NoSuchMethodException | IllegalAccessException ignored) {
            return null;
        }
    }

    private static @Nullable MethodHandle findHeightMapDataCtor() {
        try {
            return MethodHandles.publicLookup().findConstructor(
                    HeightMap.class,
                    MethodType.methodType(void.class, EditSession.class, Region.class, int[].class, boolean.class)
            );
        } catch (NoSuchMethodException | IllegalAccessException ignored) {
            return null;
        }
    }

}
