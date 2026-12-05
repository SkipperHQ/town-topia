package com.alex.test.village.villagers.lumberjack.data;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;

import static com.alex.test.village.villagers.lumberjack.data.ToyForest.BIRCH;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.JUNGLE;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.OAK;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.leafOf;
import static com.alex.test.village.villagers.lumberjack.data.TreeJudge.NO_POS;
import static com.alex.test.village.villagers.lumberjack.data.TreeJudge.pack;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** {@link GrowFoot}: a sapling that grew finds the foot of its own new tree. */
class GrowFootTest {

    private static final int SEEDS = 500;

    /** A 1x1 tree's sapling: the spot the tree grew on. */
    private static final int[][] OWN = {{0, 0}};
    /** A 2x2 tree's saplings: whichever of the four grew it. */
    private static final int[][] SQUARE = {{0, 0}, {1, 0}, {0, 1}, {1, 1}};

    /**
     * Grows the tree at 0,0 for seeds 0..SEEDS-1 and looks it up from each
     * sapling spot (y 1, on the ground at y 0); lists every seed where the foot
     * found is not the tree's own base.
     */
    private static void findsOwnFoot(String name, BiFunction<ToyForest, Random, Long> grow, int[][] saplings) {
        List<String> failures = new ArrayList<>();
        for (int seed = 0; seed < SEEDS; seed++) {
            ToyForest forest = new ToyForest();
            long base = grow.apply(forest, new Random(seed));
            for (int[] sapling : saplings) {
                long foot = GrowFoot.find(forest, sapling[0], 1, sapling[1]);
                if (foot != base) {
                    failures.add("seed " + seed + " sapling " + sapling[0] + "," + sapling[1]
                            + " found " + show(foot) + " not " + show(base));
                }
            }
        }
        assertTrue(failures.isEmpty(), name + ": " + failures.size() + " wrong: "
                + failures.subList(0, Math.min(10, failures.size())));
    }

    private static String show(long packed) {
        if (packed == NO_POS) return "none";
        return TreeJudge.x(packed) + "," + TreeJudge.y(packed) + "," + TreeJudge.z(packed);
    }

    // =========================================================================
    // Every vanilla grower: the tree's own foot.
    // =========================================================================

    @Test
    void straightTreesFindOwnFoot() {
        findsOwnFoot("oak", (f, r) -> VanillaTrees.oak(f, r, 0, 0), OWN);
        findsOwnFoot("birch", (f, r) -> VanillaTrees.blob(f, r, 0, 0, BIRCH, 5, 2, 0, 2), OWN);
        findsOwnFoot("jungle", (f, r) -> VanillaTrees.blob(f, r, 0, 0, JUNGLE, 4, 8, 0, 2), OWN);
        findsOwnFoot("swamp oak", (f, r) -> VanillaTrees.blob(f, r, 0, 0, OAK, 5, 3, 0, 3), OWN);
        findsOwnFoot("spruce", (f, r) -> VanillaTrees.spruce(f, r, 0, 0, 1, 0), OWN);
        findsOwnFoot("pine", (f, r) -> VanillaTrees.pine(f, r, 0, 0), OWN);
    }

    @Test
    void limbedTreesFindOwnFoot() {
        findsOwnFoot("fancy oak", (f, r) -> VanillaTrees.fancyOak(f, r, 0, 0), OWN);
        findsOwnFoot("cherry", (f, r) -> VanillaTrees.cherry(f, r, 0, 0), OWN);
    }

    /** Bug 2: the lean and the fork stand on the tree's own leaves, west or north of the trunk. */
    @Test
    void acaciaFindsOwnFoot() {
        findsOwnFoot("acacia", (f, r) -> VanillaTrees.acacia(f, r, 0, 0), OWN);
    }

    @Test
    void azaleaFindsOwnFoot() {
        findsOwnFoot("azalea", (f, r) -> VanillaTrees.azalea(f, r, 0, 0), OWN);
    }

    /** The roots lift the trunk 1-3 above the propagule's spot. */
    @Test
    void mangroveFootAboveRoots() {
        findsOwnFoot("mangrove", (f, r) -> VanillaTrees.mangrove(f, r, 0, 0, false), OWN);
        findsOwnFoot("tall mangrove", (f, r) -> VanillaTrees.mangrove(f, r, 0, 0, true), OWN);
    }

    /** The grow can come from any of the four saplings; the base is the low corner, as the scan lists it. */
    @Test
    void twoByTwoAnyCorner() {
        findsOwnFoot("dark oak", (f, r) -> VanillaTrees.darkOak(f, r, 0, 0), SQUARE);
        findsOwnFoot("mega spruce", (f, r) -> VanillaTrees.megaSpruce(f, r, 0, 0, false), SQUARE);
        findsOwnFoot("mega pine", (f, r) -> VanillaTrees.megaSpruce(f, r, 0, 0, true), SQUARE);
        findsOwnFoot("mega jungle", (f, r) -> VanillaTrees.megaJungle(f, r, 0, 0), SQUARE);
    }

    // =========================================================================
    // Bug 3: a sapling near a grown tree.
    // =========================================================================

    /** A tree grown 2 or less from a grown tree finds its own foot, not the neighbour's. */
    @Test
    void saplingTwoFromGrownTreeFindsOwn() {
        int[][] offsets = {{2, 0}, {0, 2}, {2, 2}, {2, 1}, {1, 2}, {-2, 0}, {0, -2}, {-2, -2}};
        List<BiFunction<ToyForest, Random, Long>> neighbours = List.of(
                (f, r) -> VanillaTrees.fancyOak(f, r, 0, 0),
                (f, r) -> VanillaTrees.acacia(f, r, 0, 0),
                (f, r) -> VanillaTrees.oak(f, r, 0, 0));
        List<String> failures = new ArrayList<>();
        for (int n = 0; n < neighbours.size(); n++) {
            for (int[] offset : offsets) {
                for (int seed = 0; seed < SEEDS; seed++) {
                    ToyForest forest = new ToyForest();
                    neighbours.get(n).apply(forest, new Random(seed));
                    // Only where the sapling's spot was free for it to grow on.
                    if (!forest.isAirOrLeaf(offset[0], 1, offset[1])) continue;
                    long own = VanillaTrees.oak(forest, new Random(seed + 7919), offset[0], offset[1]);
                    // Minecraft grows no tree whose trunk is blocked straight away.
                    TreeView.Cell trunk = forest.at(offset[0], 2, offset[1]);
                    if (trunk.kind() != TreeView.Kind.PLAIN_LOG || trunk.family() != OAK) continue;
                    long foot = GrowFoot.find(forest, offset[0], 1, offset[1]);
                    if (foot != own) {
                        failures.add("neighbour " + n + " offset " + offset[0] + "," + offset[1]
                                + " seed " + seed + " found " + show(foot));
                    }
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.size() + " wrong: "
                + failures.subList(0, Math.min(10, failures.size())));
    }

    // =========================================================================
    // What is a foot, and the rings.
    // =========================================================================

    /** A log standing on leaves is a branch, even west/north of the real trunk. */
    @Test
    void leafIsNotGround() {
        ToyForest forest = new ToyForest();
        forest.leaf(-1, 2, 0, leafOf(OAK));
        forest.log(-1, 3, 0, OAK).log(-1, 4, 0, OAK);
        forest.log(1, 1, 0, OAK).log(1, 2, 0, OAK);
        assertEquals(pack(1, 1, 0), GrowFoot.find(forest, 0, 1, 0));
    }

    /** Nothing in the sapling's column (the grow failed, or a modded tree): the nearest ring, sides first. */
    @Test
    void noOwnFootFallsBackToRings() {
        ToyForest corner = new ToyForest();
        corner.log(-1, 1, -1, OAK).log(-1, 2, -1, OAK);
        corner.log(1, 1, 0, OAK).log(1, 2, 0, OAK);
        assertEquals(pack(1, 1, 0), GrowFoot.find(corner, 0, 1, 0), "side before corner");

        ToyForest far = new ToyForest();
        far.log(2, 1, 0, OAK).log(2, 2, 0, OAK);
        assertEquals(pack(2, 1, 0), GrowFoot.find(far, 0, 1, 0), "ring two");
    }

    @Test
    void notAFoot() {
        assertEquals(NO_POS, GrowFoot.find(new ToyForest(), 0, 1, 0), "nothing there");

        ToyForest lone = new ToyForest();
        lone.log(0, 1, 0, OAK);
        assertEquals(NO_POS, GrowFoot.find(lone, 0, 1, 0), "a lone log goes nowhere");

        ToyForest post = new ToyForest();
        post.built(0, 0, 0).log(0, 1, 0, OAK).log(0, 2, 0, OAK);
        assertEquals(NO_POS, GrowFoot.find(post, 0, 1, 0), "a post on cobblestone");

        ToyForest stripped = new ToyForest();
        stripped.stripped(0, 1, 0, OAK).log(0, 2, 0, OAK);
        assertEquals(NO_POS, GrowFoot.find(stripped, 0, 1, 0), "a stripped log");
    }
}
