package com.alex.test.village.raid;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RaidRidersTest {

    private static final Set<RaiderKind> RIDERS = Set.of(RaiderKind.SKELETON_RIDER, RaiderKind.STRAY_RIDER,
            RaiderKind.BOGGED_RIDER, RaiderKind.SKELETON);

    private static int cost(List<List<RaiderKind>> waves) {
        int total = 0;
        for (List<RaiderKind> wave : waves) for (RaiderKind kind : wave) total += kind.cost();
        return total;
    }

    @Test
    void ridersStayWithinTheBudgetAndAlwaysRide() {
        Random rng = new Random(3);
        for (int budget = 4; budget <= 80; budget++) {
            for (int tier = 1; tier <= 3; tier++) {
                List<List<RaiderKind>> waves = RaidPlanner.planRiders(budget, tier, 20, rng, false, false);
                assertTrue(cost(waves) <= budget, "budget " + budget);
                boolean mounted = false;
                for (List<RaiderKind> wave : waves) {
                    assertFalse(wave.isEmpty());
                    for (RaiderKind kind : wave) {
                        assertTrue(RIDERS.contains(kind), kind.name());
                        mounted |= kind.mounted();
                    }
                }
                assertTrue(mounted, "at least one rider at budget " + budget);
            }
        }
    }

    @Test
    void footSkeletonsOnlyFromTierTwo() {
        Random rng = new Random(4);
        for (int i = 0; i < 200; i++) {
            for (List<RaiderKind> wave : RaidPlanner.planRiders(30, 1, 20, rng, false, false)) {
                assertFalse(wave.contains(RaiderKind.SKELETON));
            }
        }
    }

    @Test
    void biomesPickTheRider() {
        Random rng = new Random(5);
        for (List<RaiderKind> wave : RaidPlanner.planRiders(40, 1, 20, rng, true, false)) {
            for (RaiderKind kind : wave) assertEquals(RaiderKind.STRAY_RIDER, kind);
        }
        for (List<RaiderKind> wave : RaidPlanner.planRiders(40, 1, 20, rng, false, true)) {
            for (RaiderKind kind : wave) assertEquals(RaiderKind.BOGGED_RIDER, kind);
        }
    }

    @Test
    void oneOrTwoGroups() {
        assertEquals(1, RaidPlanner.planRiders(12, 1, 20, new Random(1), false, false).size());
        assertEquals(2, RaidPlanner.planRiders(30, 1, 20, new Random(1), false, false).size());
    }

    @Test
    void ridersOnlyComeWhereTheyAreAllowed() {
        Random rng = new Random(8);
        for (int i = 0; i < 500; i++) {
            assertNotEquals(RaidFaction.RIDERS, RaidFaction.pick(List.of(), rng, f -> f != RaidFaction.RIDERS));
        }
        boolean seen = false;
        for (int i = 0; i < 500 && !seen; i++) seen = RaidFaction.pick(List.of(), rng, f -> true) == RaidFaction.RIDERS;
        assertTrue(seen);
    }
}
