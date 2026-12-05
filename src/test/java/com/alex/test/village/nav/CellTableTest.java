package com.alex.test.village.nav;

import com.alex.test.village.nav.ToyWorld.Tile;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CellTableTest {

    private static final long NOW = 1_000_000L;
    private static final int Y = 64;

    // ----- toy driver -----

    /** Groups every cell from the world's current tiles into a new table and builds it. */
    private static CellTable<Tile> rebuildAll(ToyWorld w, TileAdapter<Tile> adapter, long now, Tile islandRoot, Tile accessRoot) {
        CellTable<Tile> table = new CellTable<>(adapter);
        for (Map.Entry<Long, List<Tile>> e : w.tilesByCell().entrySet()) table.regroup(e.getKey(), e.getValue(), now);
        table.build(islandRoot, accessRoot);
        return table;
    }

    /** Regroups only the named cells from the world's current tiles, then builds. */
    private static void regroupTouched(CellTable<Tile> table, ToyWorld w, Set<Long> cellKeys, long now, Tile islandRoot, Tile accessRoot) {
        Map<Long, List<Tile>> byCell = w.tilesByCell();
        for (long k : cellKeys) table.regroup(k, byCell.getOrDefault(k, List.of()), now);
        table.build(islandRoot, accessRoot);
    }

    /** Tiles reached from root over edges of at most maxKind, on the tiles themselves. */
    private static Set<Tile> flood(ToyWorld w, Tile root, int maxKind, long now) {
        Set<Tile> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        if (root == null) return seen;
        Deque<Tile> queue = new ArrayDeque<>();
        seen.add(root);
        queue.add(root);
        while (!queue.isEmpty()) {
            Tile u = queue.poll();
            for (Tile v : u.neighbours) {
                int k = w.adapter.kind(u, v, now);
                if (k == EdgeKind.NONE || k > maxKind) continue;
                if (seen.add(v)) queue.add(v);
            }
        }
        return seen;
    }

    private static void assertSameReachAllPairs(CellTable<Tile> actual, CellTable<Tile> expected, List<Tile> tiles, String when) {
        for (Tile a : tiles) {
            for (Tile b : tiles) {
                if (expected.reaches(a, b) != actual.reaches(a, b)) {
                    throw new AssertionError(when + ": reaches " + a + " -> " + b + " expected " + expected.reaches(a, b));
                }
            }
        }
    }

    private static void assertSameReachPairs(CellTable<Tile> actual, CellTable<Tile> expected, List<Tile[]> pairs, String when) {
        for (Tile[] p : pairs) {
            assertEquals(expected.reaches(p[0], p[1]), actual.reaches(p[0], p[1]), when + ": reaches " + p[0] + " -> " + p[1]);
        }
    }

    private static void assertSameTileAnswers(CellTable<Tile> actual, CellTable<Tile> expected, ToyWorld w, String when) {
        for (Tile t : w.tiles) {
            if (expected.accessible(t) != actual.accessible(t)) {
                throw new AssertionError(when + ": accessible " + t + " expected " + expected.accessible(t));
            }
            if (expected.isIsland(t) != actual.isIsland(t)) {
                throw new AssertionError(when + ": island " + t + " expected " + expected.isIsland(t));
            }
        }
        assertEquals(0, expected.staleQueries(), when + ": stale queries in the from-scratch table");
        assertEquals(0, actual.staleQueries(), when + ": stale queries in the patched table");
    }

    /** A full grid of routable tiles, four-way linked. */
    private static ToyWorld flatWorld(int width, int depth) {
        ToyWorld w = new ToyWorld();
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) w.add(x, Y, z);
        }
        linkGrid(w);
        return w;
    }

    private static void linkGrid(ToyWorld w) {
        for (Tile t : new ArrayList<>(w.tiles)) {
            Tile east = w.at(t.x + 1, Y, t.z);
            Tile south = w.at(t.x, Y, t.z + 1);
            if (east != null) ToyWorld.link(t, east);
            if (south != null) ToyWorld.link(t, south);
        }
    }

    private static Set<Long> cellsAround(Tile t) {
        Set<Long> keys = new HashSet<>();
        keys.add(ToyWorld.cellKeyOf(t));
        for (Tile n : t.neighbours) keys.add(ToyWorld.cellKeyOf(n));
        return keys;
    }

    // ----- tests -----

    @Test
    void answersMatchLabelsOnASmallMap() {
        // Two cells side by side: a wall with one door at x = 15, a chest top, a pit you can only drop into,
        // a failed jump on the door step, and one tile joined to nothing.
        ToyWorld w = new ToyWorld();
        for (int x = 0; x < 32; x++) {
            for (int z = 0; z < 4; z++) {
                if (x == 15 && z != 1) continue;
                w.add(x, Y, z, !(x == 5 && z == 2));
            }
        }
        linkGrid(w);
        for (int z = 0; z < 4; z++) {
            if (z == 1) continue;
            ToyWorld.unlink(w.at(23, Y, z), w.at(24, Y, z));
        }
        ToyWorld.dropInto(w.at(23, Y, 1), w.at(24, Y, 1));
        ToyWorld.fail(w.at(14, Y, 1), w.at(15, Y, 1), NOW + 1000);
        Tile lonely = w.at(30, Y, 3);
        for (Tile n : new ArrayList<>(lonely.neighbours)) ToyWorld.unlink(lonely, n);
        Tile root = w.at(0, Y, 0);

        CellTable<Tile> table = rebuildAll(w, w.adapter, NOW, root, root);
        assertEquals(2, table.cells().size());

        // The map is what the comment says it is.
        assertFalse(table.reaches(root, w.at(20, Y, 0)), "the failed door step blocks reach");
        assertTrue(table.accessible(w.at(20, Y, 0)), "but tokens past the door stay accessible");
        assertTrue(table.reaches(root, w.at(1, Y, 0)));
        assertTrue(table.reaches(w.at(20, Y, 0), w.at(25, Y, 2)), "you can drop into the pit");
        assertFalse(table.reaches(w.at(25, Y, 2), w.at(20, Y, 0)), "but not climb out");
        assertFalse(table.isIsland(w.at(25, Y, 2)), "the pit is not an island");
        assertFalse(table.reaches(root, w.at(5, Y, 2)), "floor never reaches a chest top");
        assertTrue(table.reaches(w.at(5, Y, 2), root), "but the chest top steps down to the floor");
        assertFalse(table.accessible(w.at(5, Y, 2)));
        assertFalse(table.isIsland(w.at(5, Y, 2)));
        assertTrue(table.isIsland(lonely));
        assertEquals(List.of(lonely.piece), table.islandPieces());

        // Every answer against a plain flood over the tiles.
        Set<Tile> access = flood(w, root, EdgeKind.FAILED, NOW);
        Set<Tile> sweep = flood(w, root, EdgeKind.ENTER_OFF, NOW);
        for (Tile a : w.tiles) {
            Set<Tile> reach = flood(w, a, EdgeKind.ORDINARY, NOW);
            for (Tile b : w.tiles) assertEquals(reach.contains(b), table.reaches(a, b), "reaches " + a + " -> " + b);
            assertEquals(access.contains(a), table.accessible(a), "accessible " + a);
            assertEquals(!sweep.contains(a), table.isIsland(a), "island " + a);
        }
        assertEquals(0, table.staleQueries());
    }

    @Test
    void twoEditsInARowMatchFromScratch() {
        ToyWorld w = flatWorld(48, 48);
        Tile root = w.at(0, Y, 0);
        CellTable<Tile> table = rebuildAll(w, w.adapter, NOW, root, root);
        long centre = ToyWorld.cellKey(16, Y, 16);
        assertEquals(1, table.cell(centre).pieces().size());

        List<Tile> row = new ArrayList<>();
        for (int x = 16; x < 32; x++) row.add(w.at(x, Y, 24));

        // Edit 1: the row goes; its cell and the cells its ends touched are regrouped.
        Set<Long> touched = new HashSet<>();
        for (Tile t : row) touched.addAll(cellsAround(t));
        for (Tile t : row) w.remove(t);
        regroupTouched(table, w, touched, NOW, root, root);
        assertEquals(2, table.cell(centre).pieces().size(), "the row splits the centre cell");
        CellTable<Tile> fresh = rebuildAll(w, w.sideAdapter(), NOW, root, root);
        assertSameReachAllPairs(table, fresh, w.tiles, "after removing the row");
        assertSameTileAnswers(table, fresh, w, "after removing the row");

        // Edit 2: the row comes back, seen by a regroup that starts from edit 1's pieces and links.
        for (Tile t : row) w.restore(t);
        touched = new HashSet<>();
        for (Tile t : row) touched.addAll(cellsAround(t));
        regroupTouched(table, w, touched, NOW, root, root);
        assertEquals(1, table.cell(centre).pieces().size(), "the centre cell is whole again");
        fresh = rebuildAll(w, w.sideAdapter(), NOW, root, root);
        assertSameReachAllPairs(table, fresh, w.tiles, "after restoring the row");
        assertSameTileAnswers(table, fresh, w, "after restoring the row");
        assertEquals(48 * 48, w.tiles.size());
    }

    @Test
    void failedJumpExpiryRestoresReach() {
        ToyWorld w = new ToyWorld();
        Tile a = w.add(14, Y, 0);
        Tile b = w.add(15, Y, 0);
        Tile c = w.add(16, Y, 0);
        Tile d = w.add(17, Y, 0);
        ToyWorld.link(a, b);
        ToyWorld.link(b, c);
        ToyWorld.link(c, d);
        CellTable<Tile> table = rebuildAll(w, w.adapter, NOW, a, a);
        assertTrue(table.reaches(a, d));

        long until = NOW + 1000;
        ToyWorld.fail(b, c, until);
        regroupTouched(table, w, Set.of(ToyWorld.cellKeyOf(b)), NOW, a, a);
        assertFalse(table.reaches(a, c));
        assertFalse(table.reaches(a, d));
        assertTrue(table.reaches(c, a), "the way back is not the failed step");
        assertTrue(table.accessible(c));
        assertTrue(table.accessible(d));
        assertFalse(table.isIsland(c));

        regroupTouched(table, w, Set.of(ToyWorld.cellKeyOf(b)), until, a, a);
        assertTrue(table.reaches(a, c));
        assertTrue(table.reaches(a, d));
        assertEquals(0, table.staleQueries());
    }

    @Test
    void randomEditsMatchFromScratch() {
        Random rnd = new Random(12345);
        for (int world = 0; world < 500; world++) {
            ToyWorld w = randomWorld(rnd);
            Tile islandRoot = w.tiles.get(0);
            Tile accessRoot = firstRoutable(w);
            CellTable<Tile> table = rebuildAll(w, w.adapter, NOW, islandRoot, accessRoot);
            Deque<Tile> removed = new ArrayDeque<>();
            for (int edit = 0; edit < 5; edit++) {
                String when = "world " + world + " edit " + edit;
                Set<Long> touched = new HashSet<>();
                int choice = rnd.nextInt(4);
                if (choice == 1 && removed.isEmpty()) choice = 0;
                switch (choice) {
                    case 0 -> {
                        Tile t = pickTile(w, rnd, islandRoot, accessRoot);
                        touched.addAll(cellsAround(t));
                        w.remove(t);
                        removed.push(t);
                    }
                    case 1 -> {
                        Tile t = removed.pop();
                        w.restore(t);
                        touched.addAll(cellsAround(t));
                    }
                    case 2 -> {
                        Tile[] edge = pickEdge(w, rnd);
                        ToyWorld.fail(edge[0], edge[1], NOW + 1000);
                        touched.add(ToyWorld.cellKeyOf(edge[0]));
                        touched.add(ToyWorld.cellKeyOf(edge[1]));
                    }
                    default -> {
                        Tile[] edge = pickFailedEdge(w, rnd);
                        if (edge == null) {
                            edge = pickEdge(w, rnd);
                            ToyWorld.fail(edge[0], edge[1], NOW + 1000);
                        } else {
                            ToyWorld.expire(edge[0], edge[1]);
                        }
                        touched.add(ToyWorld.cellKeyOf(edge[0]));
                        touched.add(ToyWorld.cellKeyOf(edge[1]));
                    }
                }
                regroupTouched(table, w, touched, NOW, islandRoot, accessRoot);
                CellTable<Tile> fresh = rebuildAll(w, w.sideAdapter(), NOW, islandRoot, accessRoot);
                List<Tile[]> pairs = new ArrayList<>();
                for (int i = 0; i < 50; i++) {
                    pairs.add(new Tile[] {w.tiles.get(rnd.nextInt(w.tiles.size())), w.tiles.get(rnd.nextInt(w.tiles.size()))});
                }
                assertSameReachPairs(table, fresh, pairs, when);
                assertSameTileAnswers(table, fresh, w, when);
            }
        }
    }

    @Test
    void changedSinceSeesOnlyMarkedCells() {
        CellTable<Tile> table = new CellTable<>(new ToyWorld().adapter);
        long k1 = ToyWorld.cellKey(0, Y, 0);
        long k2 = ToyWorld.cellKey(16, Y, 0);
        table.markChanged(k1, 5);
        assertTrue(table.changedSince(4, new long[] {k1}));
        assertFalse(table.changedSince(5, new long[] {k1}));
        assertFalse(table.changedSince(0, new long[] {k2}));
        assertTrue(table.changedSince(0, new long[] {k2, k1}));
        assertNotNull(table.cell(k1));
        assertTrue(table.cell(k1).pieces().isEmpty());
        assertEquals(5, table.cell(k1).changedVersion());
    }

    @Test
    void staleQueryAnswersFalseAndCounts() {
        ToyWorld w = new ToyWorld();
        Tile t = w.add(0, Y, 0);
        Tile t2 = w.add(1, Y, 0);
        ToyWorld.link(t, t2);
        CellTable<Tile> table = new CellTable<>(w.adapter);
        assertFalse(table.reaches(t, t2));
        assertEquals(1, table.staleQueries());

        // Grouped but not yet built is stale too: the piece has no index in any map.
        table.regroup(ToyWorld.cellKeyOf(t), w.tiles, NOW);
        assertFalse(table.accessible(t));
        assertEquals(2, table.staleQueries());

        table.build(t, t);
        assertTrue(table.reaches(t, t2));
        assertTrue(table.accessible(t2));
        assertEquals(2, table.staleQueries());
    }

    // ----- random worlds -----

    /** 3x3 cells of 16x16 tiles: 20% walls, 5% furniture, 3% one-way drops along x, 2% failed steps. */
    private static ToyWorld randomWorld(Random rnd) {
        ToyWorld w = new ToyWorld();
        Tile[][] grid = new Tile[48][48];
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                if (rnd.nextInt(100) < 20) continue;
                grid[x][z] = w.add(x, Y, z, rnd.nextInt(100) >= 5);
            }
        }
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                Tile t = grid[x][z];
                if (t == null) continue;
                if (x + 1 < 48 && grid[x + 1][z] != null) ToyWorld.link(t, grid[x + 1][z]);
                if (z + 1 < 48 && grid[x][z + 1] != null) ToyWorld.link(t, grid[x][z + 1]);
            }
        }
        for (int x = 0; x < 47; x++) {
            for (int z = 0; z < 48; z++) {
                Tile t = grid[x][z];
                if (t == null || grid[x + 1][z] == null) continue;
                if (rnd.nextInt(100) < 3) ToyWorld.dropInto(t, grid[x + 1][z]);
            }
        }
        for (Tile t : w.tiles) {
            for (Tile n : t.neighbours) {
                if (rnd.nextInt(100) < 2) ToyWorld.fail(t, n, NOW + 1000);
            }
        }
        return w;
    }

    private static Tile firstRoutable(ToyWorld w) {
        for (Tile t : w.tiles) if (t.routable) return t;
        throw new AssertionError("a random world with no floor at all");
    }

    private static Tile pickTile(ToyWorld w, Random rnd, Tile keep1, Tile keep2) {
        while (true) {
            Tile t = w.tiles.get(rnd.nextInt(w.tiles.size()));
            if (t != keep1 && t != keep2) return t;
        }
    }

    private static Tile[] pickEdge(ToyWorld w, Random rnd) {
        while (true) {
            Tile t = w.tiles.get(rnd.nextInt(w.tiles.size()));
            if (t.neighbours.isEmpty()) continue;
            return new Tile[] {t, t.neighbours.get(rnd.nextInt(t.neighbours.size()))};
        }
    }

    private static Tile[] pickFailedEdge(ToyWorld w, Random rnd) {
        // Walk the neighbour lists, not the identity map: its order changes from run to run.
        List<Tile[]> failed = new ArrayList<>();
        for (Tile t : w.tiles) {
            for (Tile n : t.neighbours) {
                Long until = t.failedUntil.get(n);
                if (until != null && until > NOW) failed.add(new Tile[] {t, n});
            }
        }
        return failed.isEmpty() ? null : failed.get(rnd.nextInt(failed.size()));
    }
}
