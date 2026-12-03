package me.wyne.wutils.common.range;

import me.wyne.wutils.common.Args;
import me.wyne.wutils.common.range.iterator.LocationRangeIterator;
import me.wyne.wutils.common.vector.VectorUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A {@link LocationRange} whose endpoints may reference the world's live {@link WorldBorder}
 * (on X/Z) and height limits (on Y), resolved dynamically on every query.
 */
public class BorderLocationRange extends LocationRange {

    private static final Pattern BORDER_TOKEN = Pattern.compile(
            "^([+-]?)\\s*border(?:\\s*([+-])\\s*(\\d+(?:\\.\\d+)?))?$",
            Pattern.CASE_INSENSITIVE
    );

    public enum Edge {
        MIN,
        MAX
    }

    public record Bound(@Nullable Edge edge, double value) {

        public static @NotNull Bound fixed(double value) {
            return new Bound(null, normalizeZero(value));
        }

        public static @NotNull Bound border(@NotNull Edge edge) {
            return new Bound(edge, 0.0);
        }

        public static @NotNull Bound border(@NotNull Edge edge, double offset) {
            return new Bound(edge, normalizeZero(offset));
        }

        public boolean isBorder() {
            return edge != null;
        }

        public double resolve(double minBorder, double maxBorder) {
            if (edge == null)
                return value;
            return (edge == Edge.MIN ? minBorder : maxBorder) + value;
        }

        public @NotNull String format(boolean minSide) {
            if (edge == null)
                return Double.toString(value);
            String prefix;
            if (edge == Edge.MIN)
                prefix = "-border";
            else
                prefix = minSide ? "+border" : "border";
            if (value == 0.0)
                return prefix;
            return value > 0.0 ? prefix + "+" + value : prefix + value;
        }

        private static double normalizeZero(double value) {
            return value == 0.0 ? 0.0 : value;
        }
    }

    private final Bound firstX;
    private final Bound firstY;
    private final Bound firstZ;
    private final Bound secondX;
    private final Bound secondY;
    private final Bound secondZ;

    public BorderLocationRange(@NotNull World world,
                               @NotNull Bound firstX, @NotNull Bound firstY, @NotNull Bound firstZ,
                               @NotNull Bound secondX, @NotNull Bound secondY, @NotNull Bound secondZ) {
        super(world, VectorUtils.zero(), VectorUtils.zero());
        this.firstX = firstX;
        this.firstY = firstY;
        this.firstZ = firstZ;
        this.secondX = secondX;
        this.secondY = secondY;
        this.secondZ = secondZ;
    }

    public static @NotNull BorderLocationRange fullBorder(@NotNull World world) {
        return new BorderLocationRange(
                world,
                Bound.border(Edge.MIN), Bound.border(Edge.MIN), Bound.border(Edge.MIN),
                Bound.border(Edge.MAX), Bound.border(Edge.MAX), Bound.border(Edge.MAX)
        );
    }

    public static @NotNull LocationRange parseLocationRange(@NotNull World world, @NotNull String string) {
        String trimmed = string.trim();
        if (trimmed.equalsIgnoreCase("border"))
            return fullBorder(world);
        String[] split = splitRange(trimmed);
        Bound[] first = parseSide(split[0], Edge.MIN);
        Bound[] second = parseSide(split[1], Edge.MAX);
        if (hasBorder(first) || hasBorder(second))
            return new BorderLocationRange(world, first[0], first[1], first[2], second[0], second[1], second[2]);
        return new LocationRange(world, toVector(first), toVector(second));
    }

    public static @NotNull VectorRange parseVectorRange(@NotNull World world, @NotNull String string) {
        String trimmed = string.trim();
        if (trimmed.equalsIgnoreCase("border"))
            return fullBorder(world);
        String[] split = splitRange(trimmed);
        Bound[] first = parseSide(split[0], Edge.MIN);
        Bound[] second = parseSide(split[1], Edge.MAX);
        if (hasBorder(first) || hasBorder(second))
            return new BorderLocationRange(world, first[0], first[1], first[2], second[0], second[1], second[2]);
        return new VectorRange(toVector(first), toVector(second));
    }

    private static @NotNull String[] splitRange(@NotNull String string) {
        String[] split = string.split("\\.\\.", -1);
        if (split.length != 2)
            throw new IllegalArgumentException("Invalid range: " + string);
        return split;
    }

    private static @NotNull Bound[] parseSide(@NotNull String side, @NotNull Edge defaultEdge) {
        String trimmed = side.trim();
        if (!trimmed.contains(",")) {
            Matcher matcher = BORDER_TOKEN.matcher(trimmed);
            if (matcher.matches()) {
                Bound bound = parseBound(trimmed, defaultEdge);
                // Keep Y across full world height without applying a horizontal border offset.
                return new Bound[]{bound, Bound.border(bound.edge()), bound};
            }
        }
        var args = new Args(trimmed, ",");
        return new Bound[]{
                parseBound(args.get(0), defaultEdge),
                parseBound(args.get(1), defaultEdge),
                parseBound(args.get(2), defaultEdge)
        };
    }

    private static @NotNull Bound parseBound(@NotNull String token, @NotNull Edge defaultEdge) {
        String trimmed = token.trim();
        if (trimmed.isEmpty())
            return Bound.fixed(0.0);
        Matcher matcher = BORDER_TOKEN.matcher(trimmed);
        if (matcher.matches()) {
            Edge edge = switch (matcher.group(1)) {
                case "-" -> Edge.MIN;
                case "+" -> Edge.MAX;
                default -> defaultEdge;
            };
            double offset = 0.0;
            if (matcher.group(2) != null) {
                double magnitude = Double.parseDouble(matcher.group(3));
                offset = "-".equals(matcher.group(2)) ? -magnitude : magnitude;
            }
            return Bound.border(edge, offset);
        }
        return Bound.fixed(Double.parseDouble(trimmed));
    }

    private static boolean hasBorder(@NotNull Bound[] bounds) {
        return bounds[0].isBorder() || bounds[1].isBorder() || bounds[2].isBorder();
    }

    private static @NotNull Vector toVector(@NotNull Bound[] bounds) {
        return new Vector(bounds[0].value(), bounds[1].value(), bounds[2].value());
    }

    private @NotNull VectorRange resolve() {
        World world = getWorld();
        double minX = 0.0;
        double maxX = 0.0;
        double minZ = 0.0;
        double maxZ = 0.0;
        if (firstX.isBorder() || secondX.isBorder() || firstZ.isBorder() || secondZ.isBorder()) {
            WorldBorder border = world.getWorldBorder();
            Location center = border.getCenter();
            double halfSize = border.getSize() / 2.0;
            minX = center.getX() - halfSize;
            maxX = center.getX() + halfSize;
            minZ = center.getZ() - halfSize;
            maxZ = center.getZ() + halfSize;
        }
        double minY = 0.0;
        double maxY = 0.0;
        if (firstY.isBorder() || secondY.isBorder()) {
            minY = world.getMinHeight();
            maxY = world.getMaxHeight();
        }
        Vector v1 = new Vector(
                firstX.resolve(minX, maxX),
                firstY.resolve(minY, maxY),
                firstZ.resolve(minZ, maxZ)
        );
        Vector v2 = new Vector(
                secondX.resolve(minX, maxX),
                secondY.resolve(minY, maxY),
                secondZ.resolve(minZ, maxZ)
        );
        return new VectorRange(v1, v2);
    }

    @Override
    public @NotNull Vector getMin() {
        return resolve().getMin();
    }

    @Override
    public @NotNull Vector getMax() {
        return resolve().getMax();
    }

    @Override
    public @NotNull Vector getCenter() {
        return resolve().getCenter();
    }

    @Override
    public @NotNull Vector getSpan() {
        return resolve().getSpan();
    }

    @Override
    public @NotNull Vector getRandom() {
        return resolve().getRandom();
    }

    @Override
    public boolean contains(@NotNull Vector value) {
        return resolve().contains(value);
    }

    @Override
    public @NotNull Iterator<@NotNull Vector> iterator() {
        return resolve().iterator();
    }

    @Override
    public @NotNull LocationRangeIterator locationIterator(double step) {
        VectorRange resolved = resolve();
        return new LocationRangeIterator(getWorld(), resolved.getMin(), resolved.getMax(), step);
    }

    @Override
    public @NotNull String toString() {
        if (isFullBorder())
            return "border";
        return firstX.format(true) + "," + firstY.format(true) + "," + firstZ.format(true)
                + ".."
                + secondX.format(false) + "," + secondY.format(false) + "," + secondZ.format(false);
    }

    private boolean isFullBorder() {
        return firstX.equals(Bound.border(Edge.MIN))
                && firstY.equals(Bound.border(Edge.MIN))
                && firstZ.equals(Bound.border(Edge.MIN))
                && secondX.equals(Bound.border(Edge.MAX))
                && secondY.equals(Bound.border(Edge.MAX))
                && secondZ.equals(Bound.border(Edge.MAX));
    }
}
