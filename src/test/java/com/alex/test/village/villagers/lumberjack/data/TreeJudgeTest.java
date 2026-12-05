package com.alex.test.village.villagers.lumberjack.data;

import com.alex.test.village.villagers.lumberjack.data.TreeJudge.Judgement;
import com.alex.test.village.villagers.lumberjack.data.TreeJudge.Reason;
import com.alex.test.village.villagers.lumberjack.data.TreeJudge.Rules;
import com.alex.test.village.villagers.lumberjack.data.TreeJudge.Verdict;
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
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.leafOf;
import static com.alex.test.village.villagers.lumberjack.data.TreeJudge.NO_POS;
import static com.alex.test.village.villagers.lumberjack.data.TreeJudge.pack;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreeJudgeTest {

    private static final int SEEDS = 300;

    /** The switches as the mod starts: everything on but {@code treesplit}. */
    private static final Rules DEFAULTS = new Rules(true, true, true, true, false, true, true, true, true);

    // =========================================================================
    // Every vanilla tree is a tree, under the new rules and the old ones.
    // =========================================================================

    private static void everySeedIsTree(String name, BiFunction<ToyForest, Random, Long> grow) {
        everySeedIsTree(name, grow, NO_POS);
    }

    /**
     * Grows the tree for seeds 0..SEEDS-1 and judges its base under every rule
     * set; lists every seed that is not a tree, has the wrong 2x2 corner, or
     * (new rules) is not all the logs and leaves the old rules took: a lone
     * tree shared out keeps every log, and with nobody beside it every leaf.
     */
    private static void everySeedIsTree(String name, BiFunction<ToyForest, Random, Long> grow, long anchor) {
        List<String> failures = new ArrayList<>();
        for (int seed = 0; seed < SEEDS; seed++) {
            ToyForest forest = new ToyForest();
            long base = grow.apply(forest, new Random(seed));
            Judgement old = TreeJudge.judge(forest, base, Rules.old());
            for (Rules rules : new Rules[] {Rules.all(), DEFAULTS, Rules.old()}) {
                Judgement judgement = TreeJudge.judge(forest, base, rules);
                String label = "seed " + seed + " " + label(rules) + " ";
                if (!judgement.isTree()) {
                    failures.add(label + judgement.reason() + " at " + show(judgement.where())
                            + " sides " + judgement.crownSides());
                } else if (judgement.twoByTwoAnchor() != anchor) {
                    failures.add(label + "2x2 corner " + show(judgement.twoByTwoAnchor()));
                } else if (!judgement.logs().equals(old.logs())) {
                    failures.add(label + judgement.logs().size() + " logs of " + old.logs().size());
                } else if (!judgement.leaves().equals(old.leaves())) {
                    failures.add(label + judgement.leaves().size() + " leaves of " + old.leaves().size());
                }
            }
        }
        assertTrue(failures.isEmpty(), name + ": " + failures.size() + " wrong: "
                + failures.subList(0, Math.min(10, failures.size())));
    }

    private static String label(Rules rules) {
        if (rules.equals(Rules.old())) return "old";
        return rules.split() ? "split" : "defaults";
    }

    @Test
    void oak() {
        everySeedIsTree("oak", (f, r) -> VanillaTrees.oak(f, r, 0, 0));
    }

    @Test
    void oakWithBeeNest() {
        everySeedIsTree("oak with bees", (f, r) -> {
            long base = VanillaTrees.oak(f, r, 0, 0);
            int top = 1;
            while (f.at(0, top + 1, 0).isLog()) top++;
            VanillaTrees.beeNest(f, 0, 0, top);
            return base;
        });
    }

    @Test
    void birchTall() {
        everySeedIsTree("birch", (f, r) -> VanillaTrees.blob(f, r, 0, 0, BIRCH, 5, 2, 0, 2));
        everySeedIsTree("tall birch", (f, r) -> VanillaTrees.blob(f, r, 0, 0, BIRCH, 5, 2, 6, 2));
    }

    @Test
    void jungleCocoa() {
        everySeedIsTree("jungle", (f, r) -> VanillaTrees.blob(f, r, 0, 0, JUNGLE, 4, 8, 0, 2));
    }

    @Test
    void swampOakVines() {
        everySeedIsTree("swamp oak", (f, r) -> VanillaTrees.blob(f, r, 0, 0, OAK, 5, 3, 0, 3));
    }

    @Test
    void spruceTopRadius0And1() {
        for (int offset = 0; offset <= 2; offset++) {
            for (int first = 0; first <= 1; first++) {
                int o = offset;
                int i = first;
                everySeedIsTree("spruce offset " + o + " top radius " + i,
                        (f, r) -> VanillaTrees.spruce(f, r, 0, 0, o, i));
            }
        }
    }

    @Test
    void pine() {
        everySeedIsTree("pine", (f, r) -> VanillaTrees.pine(f, r, 0, 0));
    }

    @Test
    void fancyOakLimbs() {
        everySeedIsTree("fancy oak", (f, r) -> VanillaTrees.fancyOak(f, r, 0, 0));
    }

    @Test
    void acaciaLeanFork() {
        everySeedIsTree("acacia", (f, r) -> VanillaTrees.acacia(f, r, 0, 0));
    }

    @Test
    void azaleaBend() {
        everySeedIsTree("azalea", (f, r) -> VanillaTrees.azalea(f, r, 0, 0));
    }

    @Test
    void cherry() {
        everySeedIsTree("cherry", (f, r) -> VanillaTrees.cherry(f, r, 0, 0));
    }

    @Test
    void mangroveOnRoots() {
        everySeedIsTree("mangrove", (f, r) -> VanillaTrees.mangrove(f, r, 0, 0, false));
        everySeedIsTree("tall mangrove", (f, r) -> VanillaTrees.mangrove(f, r, 0, 0, true));
    }

    /** Every 2x2 below is grown with its low corner here. */
    private static final long LOW_CORNER = pack(0, 1, 0);

    @Test
    void darkOakLeanHangingColumns2x2() {
        everySeedIsTree("dark oak", (f, r) -> VanillaTrees.darkOak(f, r, 0, 0), LOW_CORNER);
    }

    @Test
    void darkOakFromEveryCorner() {
        for (int corner = 0; corner < 4; corner++) {
            int dx = corner & 1;
            int dz = corner >> 1;
            everySeedIsTree("dark oak corner " + corner, (f, r) -> {
                VanillaTrees.darkOak(f, r, 0, 0);
                return pack(dx, 1, dz);
            }, LOW_CORNER);
        }
    }

    @Test
    void megaSpruce2x2BothTopParities() {
        everySeedIsTree("mega spruce", (f, r) -> VanillaTrees.megaSpruce(f, r, 0, 0, false), LOW_CORNER);
        everySeedIsTree("mega pine", (f, r) -> VanillaTrees.megaSpruce(f, r, 0, 0, true), LOW_CORNER);
    }

    @Test
    void megaJungleBranches2x2() {
        everySeedIsTree("mega jungle", (f, r) -> VanillaTrees.megaJungle(f, r, 0, 0), LOW_CORNER);
    }

    @Test
    void twoByTwoFoundWithNeighbourLowerOnSlope() {
        for (int seed = 0; seed < SEEDS; seed++) {
            ToyForest forest = new ToyForest();
            long base = VanillaTrees.megaSpruce(forest, new Random(seed), 0, 0, false);
            // A small spruce two lower in a dip, its trunk against the big one's side.
            for (int y = -1; y <= 3; y++) forest.log(-1, y, 0, SPRUCE);

            // The old rules looked for the square only in the group's lowest layer: the dip's.
            Judgement old = TreeJudge.judge(forest, base, Rules.old());
            assertTrue(old.isTree(), "seed " + seed + " old " + old.reason());
            assertEquals(NO_POS, old.twoByTwoAnchor(), "seed " + seed + " old");

            Judgement now = TreeJudge.judge(forest, base, DEFAULTS);
            assertTrue(now.isTree(), "seed " + seed + " defaults " + now.reason());
            assertEquals(base, now.twoByTwoAnchor(), "seed " + seed + " defaults");
            assertTrue(now.logs().contains(pack(-1, -1, 0)), "seed " + seed + ": no split, one group");

            Judgement split = TreeJudge.judge(forest, base, Rules.all());
            assertTrue(split.isTree(), "seed " + seed + " split " + split.reason());
            assertEquals(base, split.twoByTwoAnchor(), "seed " + seed + " split");
            for (int y = -1; y <= 3; y++) {
                assertFalse(split.logs().contains(pack(-1, y, 0)), "seed " + seed + ": small spruce taken");
            }
        }
    }

    @Test
    void jungleBushNotTree() {
        ToyForest forest = new ToyForest();
        long base = VanillaTrees.jungleBush(forest, new Random(1), 0, 0);
        assertEquals(Reason.TOO_SMALL, TreeJudge.judge(forest, base, Rules.all()).reason());
    }

    // =========================================================================
    // Builds next to trees.
    // =========================================================================

    /** An oak at x 0 (trunk y 1..5, leaves y 3..6 out to 2 blocks) for the build cases. */
    private static ToyForest oakAtOrigin() {
        ToyForest forest = new ToyForest();
        for (int y = 1; y <= 5; y++) forest.log(0, y, 0, OAK);
        for (int y = 3; y <= 6; y++) {
            int radius = y <= 4 ? 2 : 1;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius) continue;
                    forest.leaf(dx, y, dz, leafOf(OAK));
                }
            }
        }
        return forest;
    }

    /** A post of oak logs from y 1 up to {@code top}, clearing the leaves it stands in. */
    private static void post(ToyForest forest, int x, int z, int top) {
        for (int y = 1; y <= top; y++) forest.log(x, y, z, OAK);
    }

    /** The packed spots of one column, from {@code fromY} to {@code toY}. */
    private static Set<Long> column(int x, int z, int fromY, int toY) {
        Set<Long> logs = new LinkedHashSet<>();
        for (int y = fromY; y <= toY; y++) logs.add(pack(x, y, z));
        return logs;
    }

    /** Every log standing in one column from y 1 up. */
    private static Set<Long> columnOf(ToyForest forest, int x, int z) {
        Set<Long> logs = new LinkedHashSet<>();
        for (int y = 1; forest.at(x, y, z).isLog(); y++) logs.add(pack(x, y, z));
        return logs;
    }

    @Test
    void pillarInsideCanopyUnderRoof() {
        ToyForest forest = oakAtOrigin();
        post(forest, 2, 1, 4);
        for (int x = 1; x <= 3; x++) forest.built(x, 5, 1);
        Judgement now = TreeJudge.judge(forest, pack(2, 1, 1), Rules.all());
        assertEquals(Reason.BUILD_MARK, now.reason());
        assertEquals(pack(2, 5, 1), now.where());
        // The reported bug: the old rules felled it on the oak's leaves.
        assertTrue(TreeJudge.judge(forest, pack(2, 1, 1), Rules.old()).isTree());
        // The oak itself is still a tree.
        assertTrue(TreeJudge.judge(forest, pack(0, 1, 0), Rules.all()).isTree());
    }

    @Test
    void pillarInsideCanopyUnderRoofCaughtByCrownRuleAlone() {
        ToyForest forest = oakAtOrigin();
        post(forest, 2, 1, 4);
        for (int x = 1; x <= 3; x++) forest.built(x, 5, 1);
        for (boolean split : new boolean[] {false, true}) {
            Rules crownOnly = new Rules(true, true, false, true, split, true, true, true, true);
            assertEquals(Reason.BUILT_ON_TOP, TreeJudge.judge(forest, pack(2, 1, 1), crownOnly).reason());
        }
    }

    @Test
    void pillarUnderBeamWithRoof() {
        ToyForest forest = oakAtOrigin();
        post(forest, 3, 0, 4);
        forest.sideLog(3, 5, 0, OAK).sideLog(3, 5, 1, OAK);
        for (int z = -1; z <= 2; z++) forest.built(3, 6, z);
        Judgement now = TreeJudge.judge(forest, pack(3, 1, 0), Rules.all());
        assertEquals(Reason.BUILD_MARK, now.reason());
    }

    @Test
    void pillarOnCobblestone() {
        ToyForest forest = oakAtOrigin();
        forest.built(2, 0, 1);
        post(forest, 2, 1, 3);
        assertEquals(Reason.BUILT_GROUND, TreeJudge.judge(forest, pack(2, 1, 1), Rules.all()).reason());
        assertEquals(Reason.BUILT_GROUND, TreeJudge.judge(forest, pack(2, 1, 1), DEFAULTS).reason());
        for (boolean split : new boolean[] {false, true}) {
            Rules crownOnly = new Rules(true, true, false, true, split, true, true, true, true);
            assertEquals(Reason.BUILT_GROUND, TreeJudge.judge(forest, pack(2, 1, 1), crownOnly).reason());
        }
    }

    @Test
    void trunkOnStoneNotTree() {
        // The reported bug: stone put under the trunk of a tree the lumberjack picked.
        ToyForest forest = oakAtOrigin();
        forest.stone(0, 0, 0);
        for (Rules rules : new Rules[] {DEFAULTS, Rules.all()}) {
            Judgement now = TreeJudge.judge(forest, pack(0, 1, 0), rules);
            assertEquals(Reason.NOT_SOIL, now.reason(), label(rules));
            assertEquals(pack(0, 0, 0), now.where(), label(rules));
        }
        // treesoil off, or the old rules: any natural ground still holds it.
        Rules noSoil = new Rules(true, true, true, true, false, true, false, true, true);
        assertTrue(TreeJudge.judge(forest, pack(0, 1, 0), noSoil).isTree());
        assertTrue(TreeJudge.judge(forest, pack(0, 1, 0), Rules.old()).isTree());
    }

    @Test
    void twoByTwoOneFootOnStone() {
        for (int seed = 0; seed < 20; seed++) {
            for (int corner = 0; corner < 4; corner++) {
                ToyForest forest = new ToyForest();
                VanillaTrees.darkOak(forest, new Random(seed), 0, 0);
                forest.stone(1, 0, 1);
                long base = pack(corner & 1, 1, corner >> 1);
                for (Rules rules : new Rules[] {DEFAULTS, Rules.all()}) {
                    Judgement now = TreeJudge.judge(forest, base, rules);
                    String label = "seed " + seed + " corner " + corner + " " + label(rules);
                    assertEquals(Reason.NOT_SOIL, now.reason(), label);
                    assertEquals(pack(1, 0, 1), now.where(), label);
                }
            }
        }
    }

    @Test
    void postOnStoneBesideTreeIsBuild() {
        // A bare oak post on stone, joined to the oak's trunk by a corner.
        ToyForest forest = oakAtOrigin();
        forest.stone(1, 0, 1);
        post(forest, 1, 1, 3);
        Judgement split = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertTrue(split.isTree(), split.reason().toString());
        assertEquals(column(0, 0, 1, 5), split.logs());
        // The post itself is nobody's tree.
        assertEquals(Reason.NOT_SOIL, TreeJudge.judge(forest, pack(1, 1, 1), Rules.all()).reason());
        assertEquals(Reason.NOT_SOIL, TreeJudge.judge(forest, pack(1, 1, 1), DEFAULTS).reason());
    }

    // =========================================================================
    // Each tree's own leaves (treeleaves) and the leaf cap (leafcap).
    // =========================================================================

    @Test
    void tieLeavesLeft() {
        ToyForest forest = oakAtOrigin();
        for (int y = 1; y <= 5; y++) forest.log(4, y, 0, SPRUCE);
        for (int y = 1; y <= 4; y++) forest.stripped(-3, y, 0, OAK);
        for (Rules rules : new Rules[] {DEFAULTS, Rules.all()}) {
            Judgement now = TreeJudge.judge(forest, pack(0, 1, 0), rules);
            String label = label(rules);
            assertTrue(now.isTree(), label + " " + now.reason());
            // Two from the oak and two from the spruce: a tie stays.
            assertFalse(now.leaves().contains(pack(2, 3, 0)), label);
            assertFalse(now.leaves().contains(pack(2, 4, 1)), label);
            assertTrue(now.nearLeaves().contains(pack(2, 3, 0)), label);
            // Two from the oak, one from a stripped post: the post is nearer.
            assertFalse(now.leaves().contains(pack(-2, 3, 0)), label);
            // Touching the oak, or with no other log as near: the oak's.
            assertTrue(now.leaves().contains(pack(1, 3, 0)), label);
            assertTrue(now.leaves().contains(pack(-1, 3, 0)), label);
            assertTrue(now.leaves().contains(pack(0, 3, 2)), label);
        }
        Rules allNear = new Rules(true, true, true, true, false, true, true, false, true);
        assertTrue(TreeJudge.judge(forest, pack(0, 1, 0), allNear).leaves().contains(pack(2, 3, 0)));
    }

    @Test
    void buildingWallDoesNotKeepLeaves() {
        ToyForest forest = oakAtOrigin();
        for (int y = 1; y <= 5; y++) forest.log(3, y, 0, SPRUCE);
        // A log wall one from the leaf, the oak two: the leaf stays.
        assertFalse(TreeJudge.judge(forest, pack(0, 1, 0), DEFAULTS).leaves().contains(pack(2, 3, 0)));
        // The same wall in a town building's shell: the leaf goes with the oak.
        for (int y = 1; y <= 5; y++) forest.protect(3, y, 0);
        for (Rules rules : new Rules[] {DEFAULTS, Rules.all()}) {
            Judgement now = TreeJudge.judge(forest, pack(0, 1, 0), rules);
            assertTrue(now.isTree(), label(rules) + " " + now.reason());
            assertTrue(now.leaves().contains(pack(2, 3, 0)), label(rules));
        }
    }

    @Test
    void neighbourLeavesNotTaken() {
        // Measured 10-22 with every leaf within 2 taken: the oak beside a felled
        // fancy oak lost its crown in 6% of pairs and was never cut.
        List<String> failures = new ArrayList<>();
        int pairs = 0;
        for (int seed = 0; seed < SEEDS; seed++) {
            for (int gap = 3; gap <= 5; gap++) {
                ToyForest forest = new ToyForest();
                long fancy = VanillaTrees.fancyOak(forest, new Random(seed), 0, 0);
                long oak = VanillaTrees.oak(forest, new Random(seed * 7L + gap), gap, 0);
                Judgement before = TreeJudge.judge(forest, oak, DEFAULTS);
                Judgement felled = TreeJudge.judge(forest, fancy, DEFAULTS);
                // Joined by a limb they are one tree.
                if (!before.isTree() || !felled.isTree() || felled.logs().contains(oak)) continue;
                pairs++;
                String label = "seed " + seed + " gap " + gap + " ";
                for (long leaf : felled.leaves()) {
                    if (touches(leaf, before.logs())) failures.add(label + "took " + show(leaf));
                }
                for (long log : felled.logs()) forest.air(TreeJudge.x(log), TreeJudge.y(log), TreeJudge.z(log));
                for (long leaf : felled.leaves()) {
                    forest.air(TreeJudge.x(leaf), TreeJudge.y(leaf), TreeJudge.z(leaf));
                }
                Judgement after = TreeJudge.judge(forest, oak, DEFAULTS);
                if (!after.isTree()) failures.add(label + after.reason() + " sides " + after.crownSides());
            }
        }
        assertTrue(pairs > SEEDS / 2, "only " + pairs + " pairs apart");
        assertTrue(failures.isEmpty(), failures.size() + " wrong: "
                + failures.subList(0, Math.min(10, failures.size())));
    }

    @Test
    void overLeafCapNearestFall() {
        // Two trunks side by side, 40 high, wrapped in leaves: 1150 of them.
        ToyForest forest = new ToyForest();
        for (int y = 1; y <= 40; y++) forest.log(0, y, 0, OAK).log(1, y, 0, OAK);
        for (int x = -2; x <= 3; x++) {
            for (int y = 1; y <= 42; y++) {
                for (int z = -2; z <= 2; z++) forest.leaf(x, y, z, leafOf(OAK));
            }
        }
        Rules noCrown = new Rules(true, true, true, false, false, true, true, true, true);
        Judgement capped = TreeJudge.judge(forest, pack(0, 1, 0), noCrown);
        assertTrue(capped.isTree(), capped.reason().toString());
        assertTrue(capped.nearLeaves().size() > TreeJudge.MAX_LEAVES, capped.nearLeaves().size() + " near");
        assertEquals(TreeJudge.MAX_LEAVES, capped.leaves().size());
        // Every leaf touching a log falls; the ones left are two out.
        for (long leaf : capped.nearLeaves()) {
            if (touches(leaf, capped.logs())) assertTrue(capped.leaves().contains(leaf), show(leaf));
        }
        Rules noCap = new Rules(true, true, true, false, false, true, true, true, false);
        assertEquals(capped.nearLeaves(), TreeJudge.judge(forest, pack(0, 1, 0), noCap).leaves());
    }

    /** A log at most one block away along every axis. */
    private static boolean touches(long leaf, Set<Long> logs) {
        for (long log : logs) {
            if (Math.abs(TreeJudge.x(log) - TreeJudge.x(leaf)) <= 1
                    && Math.abs(TreeJudge.y(log) - TreeJudge.y(leaf)) <= 1
                    && Math.abs(TreeJudge.z(log) - TreeJudge.z(leaf)) <= 1) {
                return true;
            }
        }
        return false;
    }

    @Test
    void pillarAtCanopyEdgeNothingOnTop() {
        ToyForest forest = oakAtOrigin();
        post(forest, 3, 0, 4);
        Judgement now = TreeJudge.judge(forest, pack(3, 1, 0), Rules.all());
        assertEquals(Reason.NO_CROWN, now.reason());
        assertTrue(now.crownSides() < 3);
        assertTrue(TreeJudge.judge(forest, pack(3, 1, 0), Rules.old()).isTree());
    }

    @Test
    void oakPillarUnderSpruceBeam() {
        ToyForest forest = oakAtOrigin();
        post(forest, 2, 1, 3);
        forest.sideLog(2, 4, 1, SPRUCE).sideLog(2, 4, 2, SPRUCE);
        assertEquals(Reason.BUILT_ON_TOP, TreeJudge.judge(forest, pack(2, 1, 1), Rules.all()).reason());
    }

    @Test
    void strippedPillarNeverTree() {
        ToyForest forest = oakAtOrigin();
        for (int y = 1; y <= 4; y++) forest.stripped(2, y, 1, OAK);
        assertEquals(Reason.NOT_A_LOG, TreeJudge.judge(forest, pack(2, 1, 1), Rules.all()).reason());
        assertTrue(TreeJudge.judge(forest, pack(2, 1, 1), Rules.old()).isTree());
    }

    @Test
    void strippedLogOnTrunkMarksTheGroup() {
        ToyForest forest = oakAtOrigin();
        forest.log(1, 1, 1, OAK).log(1, 2, 1, OAK).stripped(1, 3, 1, OAK);
        assertEquals(Reason.BUILD_MARK, TreeJudge.judge(forest, pack(0, 1, 0), DEFAULTS).reason());
        // Split: the stump under the stripped log stands on its own ground, so the oak goes alone.
        Judgement split = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertEquals(column(0, 0, 1, 5), split.logs(), split.reason().toString());
    }

    @Test
    void barkBlockNotCut() {
        ToyForest forest = oakAtOrigin();
        forest.stripped(1, 2, 0, OAK);
        Judgement now = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertTrue(now.isTree(), now.reason().toString());
        assertFalse(now.logs().contains(pack(1, 2, 0)));
        assertTrue(TreeJudge.judge(forest, pack(0, 1, 0), Rules.old()).logs().contains(pack(1, 2, 0)));
    }

    @Test
    void logPileBesideTreeNotTaken() {
        ToyForest forest = oakAtOrigin();
        forest.sideLog(1, 1, 0, OAK).sideLog(1, 2, 0, OAK).sideLog(1, 3, 0, OAK);
        Judgement now = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertTrue(now.isTree(), now.reason().toString());
        assertFalse(now.logs().contains(pack(1, 1, 0)));
        assertFalse(now.logs().contains(pack(1, 2, 0)));
        assertFalse(now.logs().contains(pack(1, 3, 0)));
        Judgement before = TreeJudge.judge(forest, pack(0, 1, 0), Rules.old());
        assertFalse(before.logs().contains(pack(1, 1, 0)));
        assertTrue(before.logs().contains(pack(1, 2, 0)));
    }

    @Test
    void lanternPost() {
        ToyForest forest = oakAtOrigin();
        post(forest, 2, 1, 3);
        forest.builtThin(2, 4, 1);
        assertEquals(Reason.BUILD_MARK, TreeJudge.judge(forest, pack(2, 1, 1), Rules.all()).reason());
    }

    @Test
    void wallTorchOnTrunkStillTree() {
        ToyForest forest = oakAtOrigin();
        forest.builtThin(1, 2, 0);
        assertTrue(TreeJudge.judge(forest, pack(0, 1, 0), Rules.all()).isTree());
    }

    @Test
    void placedLeafRoofOnPosts() {
        ToyForest forest = oakAtOrigin();
        post(forest, 3, 3, 3);
        post(forest, 3, 5, 3);
        for (int z = 3; z <= 5; z++) {
            for (int x = 2; x <= 4; x++) forest.placedLeaf(x, 4, z, leafOf(OAK));
        }
        assertEquals(Reason.BUILD_MARK, TreeJudge.judge(forest, pack(3, 1, 3), Rules.all()).reason());
    }

    @Test
    void touchingPillarLeavesWholeGroupUntilSplit() {
        // Without treesplit a house post joined to a tree by a corner keeps
        // both standing; with it the oak is felled without the post's logs.
        ToyForest forest = oakAtOrigin();
        post(forest, 1, 1, 3);
        forest.built(1, 4, 1);
        assertEquals(Reason.BUILD_MARK, TreeJudge.judge(forest, pack(0, 1, 0), DEFAULTS).reason());
        Judgement split = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertTrue(split.isTree(), split.reason().toString());
        assertEquals(column(0, 0, 1, 5), split.logs());
        assertEquals(8, split.groupLogs());
        // The post itself is still nobody's tree.
        assertEquals(Reason.BUILD_MARK, TreeJudge.judge(forest, pack(1, 1, 1), Rules.all()).reason());
    }

    // =========================================================================
    // Round 3: one tree per trunk (treesplit), builds on their own ground, 2x2 at the foot.
    // =========================================================================

    @Test
    void treeTouchingHousePillarTakesOnlyTree() {
        // A house wall of oak posts and a top beam under a plank roof, its
        // corner post against the oak's trunk.
        ToyForest forest = oakAtOrigin();
        post(forest, 1, 1, 4);
        post(forest, 1, 4, 4);
        forest.sideLog(1, 4, 2, OAK).sideLog(1, 4, 3, OAK);
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 4; z++) forest.built(x, 5, z);
        }
        long oak = pack(0, 1, 0);
        // The reported bug: the old rules felled the house wall with the oak.
        assertTrue(TreeJudge.judge(forest, oak, Rules.old()).logs().contains(pack(1, 1, 1)));
        assertEquals(Reason.BUILD_MARK, TreeJudge.judge(forest, oak, DEFAULTS).reason());
        Judgement split = TreeJudge.judge(forest, oak, Rules.all());
        assertTrue(split.isTree(), split.reason().toString());
        assertEquals(column(0, 0, 1, 5), split.logs());
    }

    @Test
    void treehouseKeepsWholeTree() {
        // A plank floor round the trunk at y 4 and log posts standing on it.
        ToyForest forest = oakAtOrigin();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx != 0 || dz != 0) forest.built(dx, 4, dz);
            }
        }
        forest.log(1, 5, 1, OAK).log(1, 6, 1, OAK).log(-1, 5, -1, OAK).log(-1, 6, -1, OAK);
        long oak = pack(0, 1, 0);
        assertTrue(TreeJudge.judge(forest, oak, Rules.old()).isTree());
        assertEquals(Reason.BUILD_MARK, TreeJudge.judge(forest, oak, DEFAULTS).reason());
        assertEquals(Reason.BUILD_RESTS_ON_TREE, TreeJudge.judge(forest, oak, Rules.all()).reason());
    }

    // The toy lantern is not solid. In the game LevelTreeView has to say so for a
    // hanging one; this test cannot see that (check with /villager treecheck).
    @Test
    void lanternOnBranchKeepsTree() {
        ToyForest forest = oakAtOrigin();
        forest.sideLog(1, 4, 0, OAK).sideLog(2, 4, 0, OAK).builtThin(2, 3, 0);
        long oak = pack(0, 1, 0);
        assertTrue(TreeJudge.judge(forest, oak, Rules.old()).isTree());
        assertEquals(Reason.BUILD_MARK, TreeJudge.judge(forest, oak, DEFAULTS).reason());
        Judgement split = TreeJudge.judge(forest, oak, Rules.all());
        assertEquals(Reason.BUILD_RESTS_ON_TREE, split.reason());
    }

    @Test
    void tiesGoToBuild() {
        // A post with a block on top, joined to the trunk by one sideways log
        // that is one step from both.
        ToyForest forest = oakAtOrigin();
        post(forest, 2, 0, 3);
        forest.built(2, 4, 0);
        forest.sideLog(1, 3, 0, OAK);
        Judgement split = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertTrue(split.isTree(), split.reason().toString());
        assertFalse(split.logs().contains(pack(1, 3, 0)));
        assertEquals(column(0, 0, 1, 5), split.logs());
    }

    @Test
    void twoTouchingOaksEachOwnLogsAndBase() {
        int[][] offsets = {{1, 0}, {1, 1}};
        for (int[] offset : offsets) {
            for (int seed = 0; seed < SEEDS; seed++) {
                ToyForest forest = new ToyForest();
                long a = VanillaTrees.oak(forest, new Random(seed), 0, 0);
                long b = VanillaTrees.oak(forest, new Random(seed + 7919), offset[0], offset[1]);
                String label = "offset " + offset[0] + "," + offset[1] + " seed " + seed;
                Judgement old = TreeJudge.judge(forest, a, Rules.old());
                assertTrue(old.logs().contains(b), label + ": the old rules took both as one");

                Judgement treeA = TreeJudge.judge(forest, a, Rules.all());
                Judgement treeB = TreeJudge.judge(forest, b, Rules.all());
                assertTrue(treeA.isTree(), label + " a " + treeA.reason() + " at " + show(treeA.where()));
                assertTrue(treeB.isTree(), label + " b " + treeB.reason() + " at " + show(treeB.where()));
                assertEquals(columnOf(forest, 0, 0), treeA.logs(), label + " a");
                assertEquals(columnOf(forest, offset[0], offset[1]), treeB.logs(), label + " b");
            }
        }
    }

    @Test
    void terraceOakOneUpIsItsOwnTreeShortStemIsBranch() {
        // An oak one block up the slope, its trunk against the lower one's.
        ToyForest forest = oakAtOrigin();
        forest.ground(1, 1, 0);
        for (int y = 2; y <= 6; y++) forest.log(1, y, 0, OAK);
        for (int dx = 0; dx <= 2; dx++) {
            for (int dz = -1; dz <= 1; dz++) forest.leaf(dx, 7, dz, leafOf(OAK));
        }
        Judgement upper = TreeJudge.judge(forest, pack(1, 2, 0), Rules.all());
        assertTrue(upper.isTree(), upper.reason().toString());
        assertEquals(column(1, 0, 2, 6), upper.logs());
        Judgement lower = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertEquals(column(0, 0, 1, 5), lower.logs());

        // Only three logs straight up: a branch on the hillside, part of the lower tree.
        forest.air(1, 5, 0).air(1, 6, 0);
        Judgement branch = TreeJudge.judge(forest, pack(1, 2, 0), Rules.all());
        assertEquals(Reason.BRANCH, branch.reason());
        assertEquals(pack(0, 1, 0), branch.suggestedFoot());
        Judgement whole = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertTrue(whole.logs().containsAll(column(1, 0, 2, 4)), whole.reason().toString());
    }

    @Test
    void mangroveLowBranchOnRootsIsBranch() {
        int found = 0;
        for (int seed = 0; seed < SEEDS; seed++) {
            ToyForest forest = new ToyForest();
            long base = VanillaTrees.mangrove(forest, new Random(seed), 0, 0, false);
            for (long log : TreeJudge.judge(forest, base, Rules.old()).logs()) {
                int x = TreeJudge.x(log);
                int y = TreeJudge.y(log);
                int z = TreeJudge.z(log);
                if ((x == 0 && z == 0) || forest.at(x, y - 1, z).kind() != TreeView.Kind.GROUND) continue;
                // A lone log with nothing above it is no stem at all (nothing goes up from it).
                boolean logAbove = false;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) logAbove |= forest.at(x + dx, y + 1, z + dz).isLog();
                }
                if (!logAbove) continue;
                Judgement branch = TreeJudge.judge(forest, log, Rules.all());
                assertEquals(Reason.BRANCH, branch.reason(), "seed " + seed + " at " + show(log));
                assertEquals(base, branch.suggestedFoot(), "seed " + seed);
                found++;
            }
        }
        assertTrue(found > 0, "no mangrove grew a branch on its roots");
    }

    @Test
    void mergedJunglesOver256Split() {
        int merged = 0;
        for (int seed = 0; seed < SEEDS; seed++) {
            ToyForest forest = new ToyForest();
            Random random = new Random(seed);
            for (int k = 0; k < 3; k++) VanillaTrees.megaJungle(forest, random, 2 * k, 0);
            if (TreeJudge.judge(forest, pack(0, 1, 0), Rules.old()).reason() != Reason.TOO_BIG) continue;
            merged++;
            for (int k = 0; k < 3; k++) {
                long base = pack(2 * k, 1, 0);
                Judgement tree = TreeJudge.judge(forest, base, Rules.all());
                String label = "seed " + seed + " jungle " + k;
                assertTrue(tree.isTree(), label + " " + tree.reason() + " at " + show(tree.where()));
                assertTrue(tree.logs().size() <= TreeJudge.MAX_LOGS, label);
                assertEquals(base, tree.twoByTwoAnchor(), label);
                for (int other = 0; other < 3; other++) {
                    if (other == k) continue;
                    assertFalse(tree.logs().contains(pack(2 * other, 1, 0)), label + " took jungle " + other);
                }
            }
        }
        assertTrue(merged > 0, "no three jungles grew over 256 logs together");
    }

    @Test
    void edgeLogsNotTaken() {
        // A line of logs running out past the fill: the unknown starts at its
        // edge, and the tree takes only what is nearer its trunk than that.
        ToyForest forest = oakAtOrigin();
        for (int x = 1; x <= 30; x++) forest.sideLog(x, 3, 0, OAK);
        Judgement split = TreeJudge.judge(forest, pack(0, 1, 0), Rules.all());
        assertTrue(split.isTree(), split.reason().toString());
        assertTrue(split.logs().contains(pack(7, 3, 0)));
        for (int x = 8; x <= 30; x++) assertFalse(split.logs().contains(pack(x, 3, 0)), "x " + x);
        int edge = TreeJudge.MAX_HORIZONTAL_RADIUS + TreeJudge.FILL_MARGIN;
        assertEquals(column(0, 0, 1, 5).size() + edge, split.groupLogs());
    }

    @Test
    void splitWithoutMarksIsNearestTrunk() {
        ToyForest forest = oakAtOrigin();
        post(forest, 1, 1, 3);
        forest.built(1, 4, 1);
        long oak = pack(0, 1, 0);
        // Marks off, crown on: the block on the post's top still makes it a build's post.
        Judgement crown = TreeJudge.judge(forest, oak, new Rules(true, true, false, true, true, true, true, true, true));
        assertEquals(column(0, 0, 1, 5), crown.logs(), crown.reason().toString());
        // Marks and crown off: the post is just another trunk, and keeps its own logs.
        Judgement plain = TreeJudge.judge(forest, oak, new Rules(true, true, false, false, true, true, true, true, true));
        assertEquals(column(0, 0, 1, 5), plain.logs(), plain.reason().toString());
    }

    @Test
    void bareTallerPostBesideTreeNotTaken() {
        // A plain log post, nothing on or under it, taller than the oak beside it.
        ToyForest forest = oakAtOrigin();
        post(forest, 1, 1, 7);
        long oak = pack(0, 1, 0);
        // Without split the post's top hides the oak's, and both stay.
        assertEquals(Reason.NO_CROWN, TreeJudge.judge(forest, oak, DEFAULTS).reason());
        // Split: each crown is read on its own logs; the crownless post is nobody's tree.
        Judgement split = TreeJudge.judge(forest, oak, Rules.all());
        assertEquals(column(0, 0, 1, 5), split.logs(), split.reason().toString());
        assertEquals(Reason.NO_CROWN, TreeJudge.judge(forest, pack(1, 1, 1), Rules.all()).reason());
    }

    @Test
    void protectedBeamOnTreeKeepsTree() {
        // A building's protected log beam resting on a branch, no ground of its own.
        ToyForest forest = oakAtOrigin();
        forest.sideLog(1, 4, 0, OAK).sideLog(2, 4, 0, OAK).protect(2, 4, 0);
        assertEquals(Reason.KEEP_OUT, TreeJudge.judge(forest, pack(0, 1, 0), Rules.all()).reason());
        // A protected post on the ground beside it is simply left out.
        ToyForest beside = oakAtOrigin();
        post(beside, 1, 1, 3);
        beside.protect(1, 2, 1);
        Judgement split = TreeJudge.judge(beside, pack(0, 1, 0), Rules.all());
        assertEquals(column(0, 0, 1, 5), split.logs(), split.reason().toString());
        assertEquals(Reason.KEEP_OUT, TreeJudge.judge(beside, pack(0, 1, 0), DEFAULTS).reason());
    }

    @Test
    void fancyOakLimbBaseHandsOverTrunkFoot() {
        ToyForest forest = oakAtOrigin();
        forest.log(0, 6, 0, OAK).log(0, 7, 0, OAK);
        forest.sideLog(1, 6, 0, OAK).sideLog(2, 6, 0, OAK);
        forest.log(3, 6, 0, OAK).leaf(3, 5, 0, leafOf(OAK));
        for (int dx = 2; dx <= 4; dx++) {
            for (int dz = -1; dz <= 1; dz++) forest.leaf(dx, 7, dz, leafOf(OAK));
        }
        Judgement now = TreeJudge.judge(forest, pack(3, 6, 0), Rules.all());
        assertEquals(Reason.NO_GROUND, now.reason());
        assertEquals(pack(0, 1, 0), now.suggestedFoot());
        assertTrue(TreeJudge.judge(forest, now.suggestedFoot(), Rules.all()).isTree());
    }

    @Test
    void unloadedGivesCantSee() {
        ToyForest forest = oakAtOrigin().unloadFromX(2);
        assertEquals(Verdict.CANT_SEE, TreeJudge.judge(forest, pack(0, 1, 0), Rules.all()).verdict());
        assertEquals(Verdict.CANT_SEE, TreeJudge.judge(forest, pack(0, 1, 0), Rules.old()).verdict());
    }

    @Test
    void keepOutLogRefusesTree() {
        ToyForest forest = oakAtOrigin().protect(0, 3, 0);
        assertEquals(Reason.KEEP_OUT, TreeJudge.judge(forest, pack(0, 1, 0), Rules.all()).reason());
    }

    @Test
    void naturalTreeWithoutCrownLeftStanding() {
        ToyForest forest = new ToyForest();
        for (int y = 1; y <= 5; y++) forest.log(0, y, 0, OAK);
        forest.leaf(2, 3, 0, leafOf(OAK));
        assertEquals(Reason.NO_CROWN, TreeJudge.judge(forest, pack(0, 1, 0), Rules.all()).reason());
    }

    @Test
    void packMatchesBlockPosLayout() {
        long packed = pack(-30_000_000 + 7, -64, 29_999_999);
        assertEquals(-30_000_000 + 7, TreeJudge.x(packed));
        assertEquals(-64, TreeJudge.y(packed));
        assertEquals(29_999_999, TreeJudge.z(packed));
        // BlockPos.asLong(1, 2, 3) in Minecraft 1.21.1.
        assertEquals((1L << 38) | 2L | (3L << 12), pack(1, 2, 3));
    }

    private static String show(long packed) {
        return packed == TreeJudge.NO_POS ? "-"
                : TreeJudge.x(packed) + " " + TreeJudge.y(packed) + " " + TreeJudge.z(packed);
    }
}
