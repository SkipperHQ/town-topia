package com.alex.test.village.raid;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RaidPlannerTest {

    private static int cost(List<List<RaiderKind>> waves) {
        int total = 0;
        for (List<RaiderKind> wave : waves) {
            for (RaiderKind kind : wave) total += kind.cost();
        }
        return total;
    }

    @Test
    void waveCountFollowsTheBudget() {
        assertEquals(1, RaidPlanner.plan(9, 1, 20, new Random(1)).size());
        assertEquals(2, RaidPlanner.plan(10, 1, 20, new Random(1)).size());
        assertEquals(2, RaidPlanner.plan(25, 2, 20, new Random(1)).size());
        assertEquals(3, RaidPlanner.plan(26, 2, 20, new Random(1)).size());
    }

    @Test
    void neverSpendsMoreThanTheBudget() {
        for (int budget = 4; budget <= 90; budget++) {
            for (int tier = 1; tier <= 3; tier++) {
                List<List<RaiderKind>> waves = RaidPlanner.plan(budget, tier, 20, new Random(budget * 31L + tier));
                assertTrue(cost(waves) <= budget, "budget " + budget + " tier " + tier);
                for (List<RaiderKind> wave : waves) assertFalse(wave.isEmpty());
            }
        }
    }

    @Test
    void usesMostOfTheBudget() {
        for (int budget = 4; budget <= 90; budget++) {
            List<List<RaiderKind>> waves = RaidPlanner.plan(budget, 2, 20, new Random(budget));
            assertTrue(cost(waves) >= budget - 2 * waves.size(), "budget " + budget);
        }
    }

    @Test
    void tierOneSendsOnlyPillagersAndVindicators() {
        for (long seed = 0; seed < 50; seed++) {
            for (List<RaiderKind> wave : RaidPlanner.plan(40, 1, 20, new Random(seed))) {
                for (RaiderKind kind : wave) {
                    assertTrue(kind == RaiderKind.PILLAGER || kind == RaiderKind.VINDICATOR, kind.name());
                }
            }
        }
    }

    @Test
    void tierThreeLastWaveHasRavagerAndEvoker() {
        List<List<RaiderKind>> waves = RaidPlanner.plan(68, 3, 20, new Random(5));
        List<RaiderKind> last = waves.get(waves.size() - 1);
        assertTrue(last.contains(RaiderKind.RAVAGER));
        assertTrue(last.contains(RaiderKind.EVOKER));
        for (int i = 0; i < waves.size() - 1; i++) {
            assertFalse(waves.get(i).contains(RaiderKind.RAVAGER));
            assertFalse(waves.get(i).contains(RaiderKind.EVOKER));
        }
    }

    @Test
    void wavesNeverExceedTheAliveCap() {
        for (List<RaiderKind> wave : RaidPlanner.plan(90, 1, 5, new Random(9))) {
            assertTrue(wave.size() <= 5);
        }
    }

    @Test
    void sameSeedSamePlan() {
        assertEquals(RaidPlanner.plan(33, 2, 20, new Random(4)), RaidPlanner.plan(33, 2, 20, new Random(4)));
    }
}
