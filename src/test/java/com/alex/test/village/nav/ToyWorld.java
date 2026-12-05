package com.alex.test.village.nav;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * A tiny stand-in for the village map: tiles on a grid with hand-made edges, so the nav core
 * can be exercised without Minecraft on the classpath. Edge kinds follow the same four rules
 * the real adapter uses (spec 3.2), with toy flags standing in for canStepTo and failed steps.
 */
final class ToyWorld {

    static final class Tile {
        final int x;
        final int y;
        final int z;
        boolean routable;
        /** Stored edges, both directions unless a test says otherwise. */
        final List<Tile> neighbours = new ArrayList<>();
        /** Tiles this one was dropped into from: the step back up does not count. */
        final Set<Tile> dropOnlyFrom = Collections.newSetFromMap(new IdentityHashMap<>());
        /** Steps out of this tile a villager recently failed, with the time the failure wears off. */
        final Map<Tile, Long> failedUntil = new IdentityHashMap<>();
        int scratch;
        Piece<Tile> piece;

        Tile(int x, int y, int z, boolean routable) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.routable = routable;
        }

        @Override
        public String toString() {
            return "(" + x + "," + y + "," + z + (routable ? ")" : ",off)");
        }
    }

    /** The live tiles, in creation order. */
    final List<Tile> tiles = new ArrayList<>();
    private final Map<Long, Tile> byPos = new HashMap<>();

    /** The adapter the real map uses: the piece lives on the tile itself. */
    final TileAdapter<Tile> adapter = new Adapter() {
        @Override
        public Piece<Tile> piece(Tile t) {
            return t.piece;
        }

        @Override
        public void setPiece(Tile t, Piece<Tile> p) {
            t.piece = p;
        }
    };

    /**
     * An adapter that keeps pieces beside the tiles instead of on them, so a second table can be
     * built over the same world for comparison without disturbing the first table's pieces.
     */
    TileAdapter<Tile> sideAdapter() {
        Map<Tile, Piece<Tile>> store = new IdentityHashMap<>();
        return new Adapter() {
            @Override
            public Piece<Tile> piece(Tile t) {
                return store.get(t);
            }

            @Override
            public void setPiece(Tile t, Piece<Tile> p) {
                store.put(t, p);
            }
        };
    }

    private abstract static class Adapter implements TileAdapter<Tile> {
        @Override
        public Tile[] neighbours(Tile t) {
            return t.neighbours.toArray(new Tile[0]);
        }

        @Override
        public int kind(Tile from, Tile to, long now) {
            if (from.dropOnlyFrom.contains(to)) return EdgeKind.NONE;
            if (from.routable && !to.routable) return EdgeKind.ENTER_OFF;
            Long until = from.failedUntil.get(to);
            if (until != null && until > now) return EdgeKind.FAILED;
            return EdgeKind.ORDINARY;
        }

        @Override
        public long cellKey(Tile t) {
            return cellKeyOf(t);
        }

        @Override
        public int scratch(Tile t) {
            return t.scratch;
        }

        @Override
        public void setScratch(Tile t, int value) {
            t.scratch = value;
        }
    }

    Tile add(int x, int y, int z) {
        return add(x, y, z, true);
    }

    Tile add(int x, int y, int z, boolean routable) {
        Tile t = new Tile(x, y, z, routable);
        tiles.add(t);
        byPos.put(posKey(x, y, z), t);
        return t;
    }

    Tile at(int x, int y, int z) {
        return byPos.get(posKey(x, y, z));
    }

    boolean isLive(Tile t) {
        return byPos.get(posKey(t.x, t.y, t.z)) == t;
    }

    static void link(Tile a, Tile b) {
        if (!a.neighbours.contains(b)) a.neighbours.add(b);
        if (!b.neighbours.contains(a)) b.neighbours.add(a);
    }

    static void unlink(Tile a, Tile b) {
        a.neighbours.remove(b);
        b.neighbours.remove(a);
    }

    /** A step down that cannot be climbed back: a -> b counts, b -> a is stored but does not. */
    static void dropInto(Tile a, Tile b) {
        link(a, b);
        b.dropOnlyFrom.add(a);
    }

    static void fail(Tile a, Tile b, long until) {
        a.failedUntil.put(b, until);
    }

    static void expire(Tile a, Tile b) {
        a.failedUntil.remove(b);
    }

    /** Takes a tile out the way the patch does: its neighbours forget it; it keeps its own list for a later restore. */
    void remove(Tile t) {
        for (Tile n : t.neighbours) n.neighbours.remove(t);
        tiles.remove(t);
        byPos.remove(posKey(t.x, t.y, t.z));
    }

    /** Puts a removed tile back, joined again to whichever of its old neighbours are still live. */
    void restore(Tile t) {
        t.neighbours.removeIf(n -> !isLive(n));
        for (Tile n : t.neighbours) {
            if (!n.neighbours.contains(t)) n.neighbours.add(t);
        }
        tiles.add(t);
        byPos.put(posKey(t.x, t.y, t.z), t);
    }

    /** The same packing as SectionPos.asLong: x and z in 22 bits each, y in 20. */
    static long cellKey(int x, int y, int z) {
        return ((long) (x >> 4) & 0x3FFFFFL) << 42
                | ((long) (z >> 4) & 0x3FFFFFL) << 20
                | ((long) (y >> 4) & 0xFFFFFL);
    }

    static long cellKeyOf(Tile t) {
        return cellKey(t.x, t.y, t.z);
    }

    /** Live tiles grouped by cell, cells in key order so two builds over one world number pieces alike. */
    Map<Long, List<Tile>> tilesByCell() {
        Map<Long, List<Tile>> byCell = new TreeMap<>();
        for (Tile t : tiles) byCell.computeIfAbsent(cellKeyOf(t), k -> new ArrayList<>()).add(t);
        return byCell;
    }

    List<Tile> tilesIn(long cellKey) {
        List<Tile> out = new ArrayList<>();
        for (Tile t : tiles) if (cellKeyOf(t) == cellKey) out.add(t);
        return out;
    }

    private static long posKey(int x, int y, int z) {
        return ((long) x & 0xFFFFFFL) << 40 | ((long) z & 0xFFFFFFL) << 16 | ((long) y & 0xFFFFL);
    }
}
