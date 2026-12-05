package com.alex.test.village.villagers.builder.copy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * A hand-built world for {@link PlacedJudge}: flat land with rock at y -3 and below and soil
 * (grass, dirt) from -2 to 0, air above. The bare land matches it: solid up to y 0 in every
 * column, as on a flat world, unless a test raises a hill ({@link #bareTop}) or makes a lake.
 */
final class ToyLand implements LandView {

    static final int TOP = 40;

    private final Map<Long, Group> groups = new HashMap<>();
    private final Map<Long, Bare> bareCells = new HashMap<>();
    private final Map<Long, Integer> bareTops = new HashMap<>();
    private final Map<Long, Integer> waterTops = new HashMap<>();
    private final Set<Long> unknownColumns = new HashSet<>();
    private final Set<Long> footprint = new HashSet<>();
    private final Set<Long> solidNever = new HashSet<>();
    private final Set<Long> builtLogs = new HashSet<>();
    private final Set<Long> remembered = new HashSet<>();
    private int unloadedFromX = Integer.MAX_VALUE;

    static long key(int x, int y, int z) {
        return ((long) x & 0x3FFFFFF) << 38 | ((long) z & 0x3FFFFFF) << 12 | ((long) y & 0xFFF);
    }

    private static long column(int x, int z) {
        return key(x, 0, z);
    }

    @Override
    public Group group(int x, int y, int z) {
        if (x >= unloadedFromX) return Group.UNLOADED;
        Group group = groups.get(key(x, y, z));
        if (group != null) return group;
        if (y <= -3) return Group.ROCK;
        return y <= 0 ? Group.SOIL : Group.NEVER;
    }

    @Override
    public boolean solid(int x, int y, int z) {
        return group(x, y, z) != Group.NEVER || solidNever.contains(key(x, y, z));
    }

    @Override
    public Bare bare(int x, int y, int z) {
        if (unknownColumns.contains(column(x, z))) return Bare.UNKNOWN;
        Bare cell = bareCells.get(key(x, y, z));
        if (cell != null) return cell;
        if (y <= bareTops.getOrDefault(column(x, z), 0)) return Bare.SOLID;
        Integer water = waterTops.get(column(x, z));
        return water != null && y <= water ? Bare.FLUID : Bare.AIR;
    }

    @Override
    public boolean builtToday(int x, int y, int z) {
        Group group = group(x, y, z);
        return group == Group.BUILT || group.isLookalike() || (group == Group.LOG && builtLogs.contains(key(x, y, z)));
    }

    @Override
    public boolean remembered(int x, int y, int z) {
        return remembered.contains(key(x, y, z));
    }

    @Override
    public boolean insideFootprint(int x, int z) {
        return footprint.contains(column(x, z));
    }

    @Override
    public int topY() {
        return TOP;
    }

    // -------------------------------------------------------------------------
    // Building the world
    // -------------------------------------------------------------------------

    ToyLand put(int x, int y, int z, Group group) {
        groups.put(key(x, y, z), group);
        return this;
    }

    ToyLand built(int x, int y, int z) {
        return put(x, y, z, Group.BUILT);
    }

    ToyLand rock(int x, int y, int z) {
        return put(x, y, z, Group.ROCK);
    }

    ToyLand soil(int x, int y, int z) {
        return put(x, y, z, Group.SOIL);
    }

    ToyLand air(int x, int y, int z) {
        return put(x, y, z, Group.NEVER);
    }

    /** Every block of the box (inclusive) becomes this group. */
    ToyLand fill(int x0, int y0, int z0, int x1, int y1, int z1, Group group) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) put(x, y, z, group);
            }
        }
        return this;
    }

    /** The rooms and the walls around them. */
    ToyLand footprint(int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) footprint.add(column(x, z));
        }
        return this;
    }

    /** The bare land is solid up to {@code top} in these columns (a hill the generator made). */
    ToyLand bareTop(int x0, int z0, int x1, int z1, int top) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) bareTops.put(column(x, z), top);
        }
        return this;
    }

    /** The bare land is solid up to {@code floor}, then water up to {@code surface}: a lake. */
    ToyLand bareLake(int x0, int z0, int x1, int z1, int floor, int surface) {
        bareTop(x0, z0, x1, z1, floor);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) waterTops.put(column(x, z), surface);
        }
        return this;
    }

    ToyLand bareCell(int x, int y, int z, Bare bare) {
        bareCells.put(key(x, y, z), bare);
        return this;
    }

    ToyLand unknownBare(int x, int z) {
        unknownColumns.add(column(x, z));
        return this;
    }

    ToyLand solidNever(int x, int y, int z) {
        solidNever.add(key(x, y, z));
        return put(x, y, z, Group.NEVER);
    }

    ToyLand buildLog(int x, int y, int z) {
        builtLogs.add(key(x, y, z));
        return put(x, y, z, Group.LOG);
    }

    /** A player or a Builder placed this block ({@code PlacedLand}). */
    ToyLand remember(int x, int y, int z) {
        remembered.add(key(x, y, z));
        return this;
    }

    ToyLand unloadedFrom(int x) {
        unloadedFromX = x;
        return this;
    }
}
