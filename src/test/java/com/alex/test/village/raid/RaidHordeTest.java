package com.alex.test.village.raid;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RaidHordeTest {

    private static final Set<RaiderKind> HORDE = Set.of(RaiderKind.ZOMBIE, RaiderKind.HUSK, RaiderKind.DROWNED,
            RaiderKind.BABY_ZOMBIE, RaiderKind.ZOMBIE_VILLAGER, RaiderKind.BRUTE);

    private static int cost(List<List<RaiderKind>> groups) {
        int total = 0;
        for (List<RaiderKind> group : groups) for (RaiderKind kind : group) total += kind.cost();
        return total;
    }

    private static int count(List<List<RaiderKind>> groups) {
        int total = 0;
        for (List<RaiderKind> group : groups) total += group.size();
        return total;
    }

    @Test
    void hordeIsTheGivenNumberOfTheDead() {
        for (long seed = 0; seed < 20; seed++) {
            assertEquals(50, count(RaidPlanner.planHorde(50, 3, 20, new Random(seed), false, false)));
            assertEquals(7, count(RaidPlanner.planHorde(7, 1, 20, new Random(seed), false, false)));
        }
    }

    @Test
    void smallHordesComeThreeToFiveBigOnesInBiggerGroups() {
        for (long seed = 0; seed < 50; seed++) {
            List<List<RaiderKind>> small = RaidPlanner.planHorde(12, 2, 20, new Random(seed), false, false);
            for (int i = 0; i < small.size() - 1; i++) {
                int size = small.get(i).size();
                assertTrue(size >= 3 && size <= 5, "small " + size);
            }
            List<List<RaiderKind>> big = RaidPlanner.planHorde(100, 2, 20, new Random(seed), false, false);
            for (int i = 0; i < big.size() - 1; i++) {
                int size = big.get(i).size();
                assertTrue(size >= 8 && size <= 10, "big " + size);
            }
        }
    }

    @Test
    void hordeGrowsWithTheVillagesDefenseAndLevelsOff() {
        assertEquals(9, RaidMath.hordeSize(6, 0, 1.0, 100));          // young village, no guards
        assertEquals(51, RaidMath.hordeSize(28, 20, 1.0, 100));       // four or five guards
        assertEquals(76, RaidMath.hordeSize(55, 51.4, 1.0, 100));     // established
        assertEquals(100, RaidMath.hordeSize(90, 108.4, 1.0, 100));   // strong military, at the cap
        assertEquals(3, RaidMath.hordeSize(0, 0, 1.0, 100));
    }

    @Test
    void hardAndVeryHardGrowTheHordeUpToTheirCaps() {
        assertEquals(14, RaidMath.hordeSize(6, 0, 1.5, 120));
        assertEquals(18, RaidMath.hordeSize(6, 0, 2.0, 150));
        assertEquals(114, RaidMath.hordeSize(55, 51.4, 1.5, 120));
        assertEquals(120, RaidMath.hordeSize(90, 108.4, 1.5, 120));
        assertEquals(150, RaidMath.hordeSize(90, 108.4, 2.0, 150));
    }

    @Test
    void groupsNeverPassTheServerCap() {
        for (List<RaiderKind> group : RaidPlanner.planHorde(50, 2, 4, new Random(5), false, false)) {
            assertTrue(group.size() <= 4);
        }
    }

    @Test
    void onlyTheDeadComeAtNight() {
        for (long seed = 0; seed < 50; seed++) {
            for (List<RaiderKind> group : RaidPlanner.planHorde(60, 3, 20, new Random(seed), true, true)) {
                for (RaiderKind kind : group) assertTrue(HORDE.contains(kind), kind.name());
            }
        }
    }

    @Test
    void desertHordesAreHusks() {
        for (long seed = 0; seed < 50; seed++) {
            for (List<RaiderKind> group : RaidPlanner.planHorde(40, 2, 20, new Random(seed), true, false)) {
                assertFalse(group.contains(RaiderKind.ZOMBIE));
                assertFalse(group.contains(RaiderKind.DROWNED));
            }
        }
    }

    @Test
    void brutesOnlyAtTierThree() {
        for (long seed = 0; seed < 50; seed++) {
            for (List<RaiderKind> group : RaidPlanner.planHorde(60, 2, 20, new Random(seed), false, false)) {
                assertFalse(group.contains(RaiderKind.BRUTE));
            }
        }
        boolean seen = false;
        for (long seed = 0; seed < 50 && !seen; seed++) {
            for (List<RaiderKind> group : RaidPlanner.planHorde(60, 3, 20, new Random(seed), false, false)) {
                seen |= group.contains(RaiderKind.BRUTE);
            }
        }
        assertTrue(seen);
    }

    @Test
    void hardHordeGrowsUpToItsCap() {
        assertEquals(50, RaidMath.hardBudget(50, 1.0, 100));
        assertEquals(75, RaidMath.hardBudget(50, 1.5, 100));
        assertEquals(100, RaidMath.hardBudget(50, 2.0, 100));
        assertEquals(80, RaidMath.hardBudget(50, 2.0, 80));
    }

    @Test
    void sameFactionNeverThreeTimesInARow() {
        Random rng = new Random(11);
        for (int i = 0; i < 500; i++) {
            assertNotEquals(RaidFaction.WARBAND,
                    RaidFaction.pick(List.of(RaidFaction.WARBAND, RaidFaction.WARBAND), rng));
            assertNotEquals(RaidFaction.HORDE,
                    RaidFaction.pick(List.of(RaidFaction.HORDE, RaidFaction.HORDE), rng));
        }
    }

    @Test
    void factionsFollowTheirWeights() {
        Random rng = new Random(5);
        Map<RaidFaction, Integer> counts = new EnumMap<>(RaidFaction.class);
        for (int i = 0; i < 10_000; i++) counts.merge(RaidFaction.pick(List.of(), rng), 1, Integer::sum);
        double warband = counts.getOrDefault(RaidFaction.WARBAND, 0) / 10_000.0;
        // 45 of 100 (warband, horde, riders, kidnappers); the challenge is never picked.
        assertTrue(warband > 0.40 && warband < 0.50, "warband share " + warband);
        assertEquals(0, counts.getOrDefault(RaidFaction.CHALLENGE, 0));
    }

    @Test
    void factionNamesRoundTrip() {
        for (RaidFaction faction : RaidFaction.values()) assertEquals(faction, RaidFaction.byName(faction.name()));
        assertEquals(RaidFaction.WARBAND, RaidFaction.byName("nonsense"));
    }
}
