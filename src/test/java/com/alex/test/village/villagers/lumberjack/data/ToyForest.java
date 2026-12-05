package com.alex.test.village.villagers.lumberjack.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * A hand-built world for {@link TreeJudge}: dirt at y 0 and below, air above,
 * plus whatever a test places. Woods are numbers; each wood's grown leaves are
 * {@link #leafOf}, and azalea leaves fit oak, as in {@code TreeTypeRegistry}.
 */
final class ToyForest implements TreeView {

    static final int OAK = 1;
    static final int SPRUCE = 2;
    static final int BIRCH = 3;
    static final int DARK_OAK = 4;
    static final int JUNGLE = 5;
    static final int ACACIA = 6;
    static final int MANGROVE = 7;
    static final int CHERRY = 8;
    static final int AZALEA_LEAF = 200;

    private static final Cell AIR = new Cell(Kind.AIR, -1, false, false);
    private static final Cell GROUND = new Cell(Kind.GROUND, -1, false, true);

    private final Map<Long, Cell> cells = new HashMap<>();
    private final Set<Long> keptOut = new HashSet<>();
    /** Natural ground no tree grows on: stone, sand... */
    private final Set<Long> notSoil = new HashSet<>();
    private int unloadedFromX = Integer.MAX_VALUE;

    static int leafOf(int family) {
        return 100 + family;
    }

    @Override
    public Cell at(int x, int y, int z) {
        if (x >= unloadedFromX) return Cell.UNLOADED;
        Cell cell = cells.get(TreeJudge.pack(x, y, z));
        if (cell != null) return cell;
        return y <= 0 ? GROUND : AIR;
    }

    @Override
    public boolean keepOut(int x, int y, int z) {
        return keptOut.contains(TreeJudge.pack(x, y, z));
    }

    @Override
    public boolean soil(int x, int y, int z) {
        return at(x, y, z).kind() == Kind.GROUND && !notSoil.contains(TreeJudge.pack(x, y, z));
    }

    @Override
    public boolean leafFits(int logFamily, int leafFamily) {
        return leafFamily == leafOf(logFamily) || (logFamily == OAK && leafFamily == AZALEA_LEAF);
    }

    private ToyForest put(int x, int y, int z, Cell cell) {
        cells.put(TreeJudge.pack(x, y, z), cell);
        notSoil.remove(TreeJudge.pack(x, y, z));
        return this;
    }

    ToyForest log(int x, int y, int z, int family) {
        return put(x, y, z, new Cell(Kind.PLAIN_LOG, family, true, true));
    }

    /** A log on its side. */
    ToyForest sideLog(int x, int y, int z, int family) {
        return put(x, y, z, new Cell(Kind.PLAIN_LOG, family, false, true));
    }

    ToyForest stripped(int x, int y, int z, int family) {
        return put(x, y, z, new Cell(Kind.BARK_OR_STRIPPED, family, true, true));
    }

    /** A grown leaf, only where a tree could put one (air or leaves), as {@code tryPlaceLeaf}. */
    boolean leaf(int x, int y, int z, int leafId) {
        Kind kind = at(x, y, z).kind();
        if (kind != Kind.AIR && kind != Kind.NATURAL_LEAF && kind != Kind.OTHER) return false;
        put(x, y, z, new Cell(Kind.NATURAL_LEAF, leafId, false, true));
        return true;
    }

    ToyForest placedLeaf(int x, int y, int z, int leafId) {
        return put(x, y, z, new Cell(Kind.PLACED_LEAF, leafId, false, true));
    }

    /** Planks, cobblestone, glass... */
    ToyForest built(int x, int y, int z) {
        return put(x, y, z, new Cell(Kind.BUILT, -1, false, true));
    }

    /** A torch or lantern: built, not solid. */
    ToyForest builtThin(int x, int y, int z) {
        return put(x, y, z, new Cell(Kind.BUILT, -1, false, false));
    }

    ToyForest ground(int x, int y, int z) {
        return put(x, y, z, GROUND);
    }

    /** Stone, sand, an ore...: natural ground, not soil. */
    ToyForest stone(int x, int y, int z) {
        put(x, y, z, GROUND);
        notSoil.add(TreeJudge.pack(x, y, z));
        return this;
    }

    ToyForest air(int x, int y, int z) {
        return put(x, y, z, AIR);
    }

    ToyForest protect(int x, int y, int z) {
        keptOut.add(TreeJudge.pack(x, y, z));
        return this;
    }

    /** Every block from this x on is in an unloaded chunk. */
    ToyForest unloadFromX(int x) {
        unloadedFromX = x;
        return this;
    }

    boolean isAirOrLeaf(int x, int y, int z) {
        Kind kind = at(x, y, z).kind();
        return kind == Kind.AIR || kind == Kind.NATURAL_LEAF;
    }

    /** Places a log the way a trunk placer does: only over air or leaves. */
    boolean growLog(int x, int y, int z, int family, boolean upright) {
        if (!isAirOrLeaf(x, y, z)) return false;
        put(x, y, z, new Cell(Kind.PLAIN_LOG, family, upright, true));
        return true;
    }

    /** Which spots of a leaf row a foliage placer leaves out. */
    interface Skip {
        boolean skip(Random random, int signedX, int signedZ, int x, int localY, int z, int range, boolean large);
    }

    /** Minecraft's {@code FoliagePlacer.placeLeavesRow}. */
    void leavesRow(Random random, int cx, int cy, int cz, int range, int localY, boolean large, int leafId, Skip skip) {
        int extra = large ? 1 : 0;
        for (int dx = -range; dx <= range + extra; dx++) {
            for (int dz = -range; dz <= range + extra; dz++) {
                int ax = large ? Math.min(Math.abs(dx), Math.abs(dx - 1)) : Math.abs(dx);
                int az = large ? Math.min(Math.abs(dz), Math.abs(dz - 1)) : Math.abs(dz);
                if (!skip.skip(random, dx, dz, ax, localY, az, range, large)) {
                    leaf(cx + dx, cy + localY, cz + dz, leafId);
                }
            }
        }
    }
}
