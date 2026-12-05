package com.alex.test.village.villagers.lumberjack.data;

import com.alex.test.village.villagers.lumberjack.data.TreeJudge.Judgement;
import com.alex.test.village.villagers.lumberjack.data.TreeJudge.Rules;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;

import static com.alex.test.village.villagers.lumberjack.data.ToyForest.BIRCH;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.JUNGLE;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.OAK;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.SPRUCE;
import static com.alex.test.village.villagers.lumberjack.data.TreeJudge.NO_POS;
import static com.alex.test.village.villagers.lumberjack.data.TreeJudge.pack;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** {@link TreeJudge#otherTrunks} ({@code replantall}): every trunk of a felled group gets its sapling back. */
class OtherTrunksTest {

    private static final int SEEDS = 300;

    /** The switches as the mod starts: everything on but {@code treesplit}. */
    private static final Rules DEFAULTS = new Rules(true, true, true, true, false, true, true, true, true);

    /** The spot(s) the felled base replants already, as {@code TreeStructure.saplingPositions}. */
    private static Set<Long> mainSpot(Judgement judgement, long base, boolean squares) {
        long anchor = judgement.twoByTwoAnchor();
        if (!squares || anchor == NO_POS) return Set.of(base);
        int x = TreeJudge.x(anchor);
        int y = TreeJudge.y(anchor);
        int z = TreeJudge.z(anchor);
        return Set.of(anchor, pack(x + 1, y, z), pack(x, y, z + 1), pack(x + 1, y, z + 1));
    }

    private static List<List<Long>> others(ToyForest forest, long base, boolean squares) {
        Judgement judgement = TreeJudge.judge(forest, base, DEFAULTS);
        if (!judgement.isTree()) return null;
        return TreeJudge.otherTrunks(forest, judgement.logs(), mainSpot(judgement, base, squares), squares);
    }

    private static String show(long packed) {
        return TreeJudge.x(packed) + "," + TreeJudge.y(packed) + "," + TreeJudge.z(packed);
    }

    // =========================================================================
    // A lone tree: nothing more than today.
    // =========================================================================

    private static void loneTree(String name, BiFunction<ToyForest, Random, Long> grow, boolean squares) {
        List<String> failures = new ArrayList<>();
        for (int seed = 0; seed < SEEDS; seed++) {
            ToyForest forest = new ToyForest();
            long base = grow.apply(forest, new Random(seed));
            List<List<Long>> others = others(forest, base, squares);
            if (others != null && !others.isEmpty()) {
                failures.add("seed " + seed + " other trunk at " + show(others.get(0).get(0)));
            }
        }
        assertTrue(failures.isEmpty(), name + ": " + failures.size() + " wrong: "
                + failures.subList(0, Math.min(10, failures.size())));
    }

    /**
     * Not mangrove: four of its branches in a row the same way off the bottom
     * stand straight on its roots, and that is a trunk to the split as well. Its
     * propagule does not take on roots, so the planting check skips it.
     */
    @Test
    void loneTreesHaveNoOtherTrunk() {
        loneTree("oak", (f, r) -> VanillaTrees.oak(f, r, 0, 0), false);
        loneTree("birch", (f, r) -> VanillaTrees.blob(f, r, 0, 0, BIRCH, 5, 2, 0, 2), false);
        loneTree("jungle", (f, r) -> VanillaTrees.blob(f, r, 0, 0, JUNGLE, 4, 8, 0, 2), true);
        loneTree("swamp oak", (f, r) -> VanillaTrees.blob(f, r, 0, 0, OAK, 5, 3, 0, 3), false);
        loneTree("spruce", (f, r) -> VanillaTrees.spruce(f, r, 0, 0, 1, 0), true);
        loneTree("pine", (f, r) -> VanillaTrees.pine(f, r, 0, 0), true);
        loneTree("fancy oak", (f, r) -> VanillaTrees.fancyOak(f, r, 0, 0), false);
        loneTree("cherry", (f, r) -> VanillaTrees.cherry(f, r, 0, 0), false);
        loneTree("acacia", (f, r) -> VanillaTrees.acacia(f, r, 0, 0), false);
        loneTree("azalea", (f, r) -> VanillaTrees.azalea(f, r, 0, 0), false);
        loneTree("dark oak", (f, r) -> VanillaTrees.darkOak(f, r, 0, 0), true);
        loneTree("mega spruce", (f, r) -> VanillaTrees.megaSpruce(f, r, 0, 0, false), true);
        loneTree("mega pine", (f, r) -> VanillaTrees.megaSpruce(f, r, 0, 0, true), true);
        loneTree("mega jungle", (f, r) -> VanillaTrees.megaJungle(f, r, 0, 0), true);
    }

    // =========================================================================
    // Touching trees felled as one: the other trunk, from either base.
    // =========================================================================

    @Test
    void joinedOaksReplantEachOther() {
        int[][] offsets = {{2, 0}, {0, 2}, {2, 2}, {2, 1}, {1, 2}, {-2, 0}, {0, -2}, {-2, -2}, {1, 0}, {0, 1}};
        List<BiFunction<ToyForest, Random, Long>> neighbours = List.of(
                (f, r) -> VanillaTrees.fancyOak(f, r, 0, 0),
                (f, r) -> VanillaTrees.oak(f, r, 0, 0));
        List<String> failures = new ArrayList<>();
        int joined = 0;
        for (int n = 0; n < neighbours.size(); n++) {
            for (int[] offset : offsets) {
                for (int seed = 0; seed < SEEDS; seed++) {
                    ToyForest forest = new ToyForest();
                    long first = neighbours.get(n).apply(forest, new Random(seed));
                    if (!forest.isAirOrLeaf(offset[0], 1, offset[1])) continue;
                    long second = VanillaTrees.oak(forest, new Random(seed + 7919), offset[0], offset[1]);
                    if (!forest.at(offset[0], 2, offset[1]).isLog()) continue;
                    String where = "neighbour " + n + " offset " + offset[0] + "," + offset[1] + " seed " + seed;
                    for (long[] pair : new long[][] {{first, second}, {second, first}}) {
                        Judgement judgement = TreeJudge.judge(forest, pair[0], DEFAULTS);
                        if (!judgement.isTree()) continue;
                        boolean together = judgement.logs().contains(pair[1]);
                        if (together) joined++;
                        List<List<Long>> expected = together ? List.of(List.of(pair[1])) : List.of();
                        List<List<Long>> found = TreeJudge.otherTrunks(forest, judgement.logs(), Set.of(pair[0]), false);
                        if (!found.equals(expected)) {
                            failures.add(where + " from " + show(pair[0]) + " found " + found.size());
                        }
                    }
                }
            }
        }
        assertTrue(joined > 0, "no joined pair was felled as one tree: the test proves nothing");
        assertTrue(failures.isEmpty(), failures.size() + " wrong: "
                + failures.subList(0, Math.min(10, failures.size())));
    }

    /** A small spruce in a dip against a big one: one spruce sapling there, the 2x2 at the big one. */
    @Test
    void smallSpruceBesideBigOne() {
        for (int seed = 0; seed < SEEDS; seed++) {
            ToyForest forest = new ToyForest();
            long base = VanillaTrees.megaSpruce(forest, new Random(seed), 0, 0, false);
            for (int y = -1; y <= 3; y++) forest.log(-1, y, 0, SPRUCE);
            List<List<Long>> others = others(forest, base, true);
            assertEquals(List.of(List.of(pack(-1, -1, 0))), others, "seed " + seed);
        }
    }

    /** Two dark oaks side by side: the other one's whole square. */
    @Test
    void twoDarkOaksSideBySide() {
        int felledAsOne = 0;
        for (int seed = 0; seed < SEEDS; seed++) {
            ToyForest forest = new ToyForest();
            long base = VanillaTrees.darkOak(forest, new Random(seed), 0, 0);
            VanillaTrees.darkOak(forest, new Random(seed + 7919), 2, 0);
            List<List<Long>> others = others(forest, base, true);
            if (others == null) continue;
            felledAsOne++;
            assertEquals(List.of(List.of(pack(2, 1, 0), pack(3, 1, 0), pack(2, 1, 1), pack(3, 1, 1))),
                    others, "seed " + seed);
        }
        assertTrue(felledAsOne > 0, "never a tree: the test proves nothing");
    }

    // =========================================================================
    // What is not a trunk to replant.
    // =========================================================================

    private static Set<Long> column(int x, int z, int fromY, int toY) {
        Set<Long> logs = new LinkedHashSet<>();
        for (int y = fromY; y <= toY; y++) logs.add(pack(x, y, z));
        return logs;
    }

    private static Set<Long> logsOf(ToyForest forest, Set<Long> logs) {
        for (long log : logs) forest.log(TreeJudge.x(log), TreeJudge.y(log), TreeJudge.z(log), OAK);
        return logs;
    }

    /** A short stem on a bump beside the trunk's foot, leaning on it: a branch, no sapling. Four tall: a trunk. */
    @Test
    void branchOnTheGroundIsNoTrunk() {
        ToyForest shortStem = new ToyForest();
        Set<Long> logs = new LinkedHashSet<>(column(0, 0, 1, 6));
        shortStem.ground(1, 1, 0);
        logs.addAll(column(1, 0, 2, 3));
        logsOf(shortStem, logs);
        assertEquals(List.of(), TreeJudge.otherTrunks(shortStem, logs, Set.of(pack(0, 1, 0)), false));

        ToyForest tallStem = new ToyForest();
        logs = new LinkedHashSet<>(column(0, 0, 1, 6));
        tallStem.ground(1, 1, 0);
        logs.addAll(column(1, 0, 2, 5));
        logsOf(tallStem, logs);
        assertEquals(List.of(List.of(pack(1, 2, 0))),
                TreeJudge.otherTrunks(tallStem, logs, Set.of(pack(0, 1, 0)), false));
    }

    @Test
    void postOnCobblestoneOrStrippedFootIsNoTrunk() {
        ToyForest post = new ToyForest();
        Set<Long> logs = new LinkedHashSet<>(column(0, 0, 1, 6));
        logs.addAll(column(1, 0, 1, 3));
        logsOf(post, logs);
        post.built(1, 0, 0);
        assertEquals(List.of(), TreeJudge.otherTrunks(post, logs, Set.of(pack(0, 1, 0)), false));

        ToyForest stripped = new ToyForest();
        logsOf(stripped, logs);
        stripped.stripped(1, 1, 0, OAK);
        assertEquals(List.of(), TreeJudge.otherTrunks(stripped, logs, Set.of(pack(0, 1, 0)), false));
    }

    /** Four trunks in a square: one 2x2 for a kind that grows them, four singles for one that does not. */
    @Test
    void squareOfFeet() {
        ToyForest forest = new ToyForest();
        Set<Long> logs = new LinkedHashSet<>(column(0, 0, 1, 6));
        for (int[] d : new int[][] {{2, 0}, {3, 0}, {2, 1}, {3, 1}}) logs.addAll(column(d[0], d[1], 1, 6));
        logs.addAll(column(1, 0, 4, 4));
        logsOf(forest, logs);
        Set<Long> skip = Set.of(pack(0, 1, 0));
        assertEquals(List.of(List.of(pack(2, 1, 0), pack(3, 1, 0), pack(2, 1, 1), pack(3, 1, 1))),
                TreeJudge.otherTrunks(forest, logs, skip, true));
        assertEquals(List.of(List.of(pack(2, 1, 0)), List.of(pack(3, 1, 0)), List.of(pack(2, 1, 1)),
                        List.of(pack(3, 1, 1))),
                TreeJudge.otherTrunks(forest, logs, skip, false));
    }

    /** The felled base's own spot is never a second time. */
    @Test
    void mainSpotSkipped() {
        ToyForest forest = new ToyForest();
        Set<Long> logs = new LinkedHashSet<>(column(0, 0, 1, 6));
        logsOf(forest, logs);
        assertEquals(List.of(), TreeJudge.otherTrunks(forest, logs, Set.of(pack(0, 1, 0)), false));
        assertEquals(List.of(List.of(pack(0, 1, 0))), TreeJudge.otherTrunks(forest, logs, Set.of(), false));
    }
}
