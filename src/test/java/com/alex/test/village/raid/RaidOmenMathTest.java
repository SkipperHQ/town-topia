package com.alex.test.village.raid;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RaidOmenMathTest {

    @Test
    void waveCountByDifficultyAndLevel() {
        assertEquals(3, RaidOmenMath.waveCount(0, 1));
        assertEquals(5, RaidOmenMath.waveCount(1, 1));
        assertEquals(7, RaidOmenMath.waveCount(2, 1));
        for (int level = 2; level <= 5; level++) {
            assertEquals(4, RaidOmenMath.waveCount(0, level));
            assertEquals(6, RaidOmenMath.waveCount(1, level));
            assertEquals(8, RaidOmenMath.waveCount(2, level));
        }
    }

    @Test
    void romanNumerals() {
        assertEquals("I", RaidOmenMath.roman(1));
        assertEquals("III", RaidOmenMath.roman(3));
        assertEquals("IV", RaidOmenMath.roman(4));
        assertEquals("V", RaidOmenMath.roman(5));
        assertEquals("V", RaidOmenMath.roman(9));
        assertEquals("I", RaidOmenMath.roman(0));
    }

    @Test
    void sizeMultiplierGrowsByFifteenPercentPerLevel() {
        assertEquals(1.0, RaidOmenMath.sizeMultiplier(1), 1e-9);
        assertEquals(1.15, RaidOmenMath.sizeMultiplier(2), 1e-9);
        assertEquals(1.3, RaidOmenMath.sizeMultiplier(3), 1e-9);
        assertEquals(1.45, RaidOmenMath.sizeMultiplier(4), 1e-9);
        assertEquals(1.6, RaidOmenMath.sizeMultiplier(5), 1e-9);
    }

    @Test
    void strengthIsCappedByDefense() {
        // No defense: 10, grown by the level.
        assertEquals(10, RaidOmenMath.strength(100, 0, 1.0, 1));
        assertEquals(16, RaidOmenMath.strength(100, 0, 1.0, 5));
        // Defense 4: twice that.
        assertEquals(8, RaidOmenMath.strength(100, 4, 1.0, 1));
        // Under the cap the threat counts, scaled by difficulty.
        assertEquals(14, RaidOmenMath.strength(20, 50, 0.7, 1));
        assertEquals(26, RaidOmenMath.strength(20, 50, 1.3, 1));
    }

    @Test
    void strengthIsNeverUnderSix() {
        assertEquals(6, RaidOmenMath.strength(0, 0, 1.0, 1));
        assertEquals(6, RaidOmenMath.strength(2, 10, 0.7, 1));
    }

    @Test
    void waveBudgetsGrow() {
        int previous = 0;
        for (int wave = 0; wave < 8; wave++) {
            int budget = RaidOmenMath.waveBudget(30, wave);
            assertTrue(budget > previous, "wave " + wave);
            previous = budget;
        }
        assertEquals(12, RaidOmenMath.waveBudget(30, 0));
        assertEquals(6, RaidOmenMath.waveBudget(6, 0));
        assertEquals(12, RaidOmenMath.waveBudget(12, 4));
    }

    @Test
    void planRespectsMaxAliveAndNeverHasAnEmptyWave() {
        for (int strength = 6; strength <= 60; strength += 6) {
            for (int cap = 1; cap <= 8; cap++) {
                List<List<RaiderKind>> plan = RaidOmenMath.plan(strength, 8, 5, cap, new Random(strength * 31L + cap));
                assertEquals(8, plan.size());
                for (List<RaiderKind> wave : plan) {
                    assertFalse(wave.isEmpty());
                    assertTrue(wave.stream().filter(k -> !k.boss()).count() <= cap, "strength " + strength + " cap " + cap);
                }
            }
        }
    }

    @Test
    void warlordOnlyInTheLastWaveExactlyOnce() {
        for (int seed = 0; seed < 200; seed++) {
            for (int waves = 3; waves <= 8; waves++) {
                List<List<RaiderKind>> plan = RaidOmenMath.plan(30, waves, 3, 20, new Random(seed));
                for (int i = 0; i < waves; i++) {
                    long warlords = plan.get(i).stream().filter(k -> k == RaiderKind.WARLORD).count();
                    assertEquals(i == waves - 1 ? 1 : 0, warlords, "seed " + seed + " wave " + i);
                }
            }
        }
    }

    @Test
    void lastWaveSpendsHalfItsBudgetOnRegulars() {
        for (int seed = 0; seed < 50; seed++) {
            List<List<RaiderKind>> plan = RaidOmenMath.plan(30, 6, 3, 40, new Random(seed));
            int cost = plan.get(5).stream().mapToInt(RaiderKind::cost).sum();
            assertTrue(cost <= Math.round(RaidOmenMath.waveBudget(30, 5) * RaidOmenMath.WARLORD_WAVE_SHARE),
                    "seed " + seed + " cost " + cost);
        }
    }

    @Test
    void warlordComesEvenWhenMaxAliveIsOne() {
        List<RaiderKind> last = RaidOmenMath.plan(30, 5, 1, 1, new Random(1)).get(4);
        assertTrue(last.contains(RaiderKind.WARLORD));
        assertTrue(last.stream().filter(k -> !k.boss()).count() <= 1);
    }

    @Test
    void earlierWavesMatchALongerRaid() {
        for (int seed = 0; seed < 50; seed++) {
            assertEquals(RaidOmenMath.plan(30, 7, 3, 20, new Random(seed)).subList(0, 5),
                    RaidOmenMath.plan(30, 6, 3, 20, new Random(seed)).subList(0, 5), "seed " + seed);
        }
    }

    @Test
    void harderRaidersComeLater() {
        for (int seed = 0; seed < 200; seed++) {
            List<List<RaiderKind>> plan = RaidOmenMath.plan(40, 8, 3, 20, new Random(seed));
            for (int i = 0; i < plan.size(); i++) {
                List<RaiderKind> wave = plan.get(i);
                if (i < 1) assertFalse(wave.contains(RaiderKind.WITCH), "witch in wave " + i);
                if (i < 2) assertFalse(wave.contains(RaiderKind.EVOKER), "evoker in wave " + i);
                if (i < 3) assertFalse(wave.contains(RaiderKind.RAVAGER), "ravager in wave " + i);
                assertTrue(wave.stream().filter(k -> k == RaiderKind.RAVAGER).count() <= 1);
            }
        }
    }

    @Test
    void bigWavesGetTheirSpecials() {
        List<List<RaiderKind>> plan = RaidOmenMath.plan(40, 6, 3, 20, new Random(3));
        assertTrue(plan.get(3).contains(RaiderKind.RAVAGER));
        assertTrue(plan.get(2).contains(RaiderKind.EVOKER));
        assertTrue(plan.get(5).contains(RaiderKind.RAVAGER));
    }

    @Test
    void waveSpendsNoMoreThanItsBudget() {
        for (int seed = 0; seed < 50; seed++) {
            List<List<RaiderKind>> plan = RaidOmenMath.plan(30, 6, 3, 40, new Random(seed));
            for (int i = 0; i < plan.size(); i++) {
                int cost = plan.get(i).stream().mapToInt(RaiderKind::cost).sum();
                assertTrue(cost <= RaidOmenMath.waveBudget(30, i), "wave " + i + " cost " + cost);
            }
        }
    }

    @Test
    void deathLimitIsThirtyPercentOfTheVillagers() {
        assertEquals(3, RaidOmenMath.deathLimit(0));
        assertEquals(3, RaidOmenMath.deathLimit(3));
        assertEquals(3, RaidOmenMath.deathLimit(10));
        assertEquals(6, RaidOmenMath.deathLimit(20));
        assertEquals(9, RaidOmenMath.deathLimit(30));
        for (int villagers = 3; villagers <= 100; villagers++) {
            int limit = RaidOmenMath.deathLimit(villagers);
            assertTrue(limit >= 3 && limit <= villagers, "villagers " + villagers);
        }
    }

    @Test
    void defenderFloorGrowsWithTheVillage() {
        assertEquals(0, RaidOmenMath.defenderFloor(20, 0));
        assertEquals(1, RaidOmenMath.defenderFloor(8, 3));
        assertEquals(1, RaidOmenMath.defenderFloor(15, 6));
        assertEquals(2, RaidOmenMath.defenderFloor(16, 6));
        assertEquals(2, RaidOmenMath.defenderFloor(40, 12));
    }

    @Test
    void lostNeedsBothTheDeathsAndTheDefendersSpent() {
        // 20 villagers, 6 defenders: lost at 6 dead and 2 defenders left.
        assertFalse(RaidOmenMath.lost(5, 20, 6, 2));
        assertFalse(RaidOmenMath.lost(9, 20, 6, 3));
        assertTrue(RaidOmenMath.lost(6, 20, 6, 2));
        assertTrue(RaidOmenMath.lost(8, 20, 6, 0));
        // Small village, 4 defenders: one left is the floor.
        assertFalse(RaidOmenMath.lost(5, 10, 4, 2));
        assertTrue(RaidOmenMath.lost(3, 10, 4, 1));
        // No defenders at all: only the deaths count.
        assertFalse(RaidOmenMath.lost(5, 20, 0, 0));
        assertTrue(RaidOmenMath.lost(6, 20, 0, 0));
    }

    @Test
    void brinkWarnsOneStepBeforeTheLoss() {
        // Deaths are enough, one defender above the floor.
        assertTrue(RaidOmenMath.onTheBrink(7, 20, 6, 3));
        // Defenders are spent, one death short.
        assertTrue(RaidOmenMath.onTheBrink(5, 20, 6, 2));
        // Already lost, or still far away.
        assertFalse(RaidOmenMath.onTheBrink(6, 20, 6, 2));
        assertFalse(RaidOmenMath.onTheBrink(2, 20, 6, 5));
        assertFalse(RaidOmenMath.onTheBrink(7, 20, 6, 5));
    }

    @Test
    void omenGradeUsesTheLossFlag() {
        assertEquals(RaidResult.FLAWLESS, RaidOmenMath.grade(true, 0, 0, false));
        assertEquals(RaidResult.VICTORY, RaidOmenMath.grade(true, 1, 0, false));
        assertEquals(RaidResult.COSTLY, RaidOmenMath.grade(true, 7, 0, false));
        assertEquals(RaidResult.DEFEAT, RaidOmenMath.grade(true, 0, 0, true));
        assertEquals(RaidResult.DEFEAT, RaidOmenMath.grade(false, 0, 1, false));
        assertEquals(RaidResult.VICTORY, RaidOmenMath.grade(false, 0, 0, false));
    }

    @Test
    void fameFollowsTheLevel() {
        assertEquals(12, RaidOmenMath.fameChange(RaidResult.FLAWLESS, 1));
        assertEquals(28, RaidOmenMath.fameChange(RaidResult.FLAWLESS, 5));
        assertEquals(8, RaidOmenMath.fameChange(RaidResult.VICTORY, 1));
        assertEquals(5, RaidOmenMath.fameChange(RaidResult.COSTLY, 3));
        for (int level = 1; level <= 5; level++) {
            assertEquals(-10, RaidOmenMath.fameChange(RaidResult.DEFEAT, level));
        }
    }

    @Test
    void practiceGrowsWithTheLevel() {
        assertEquals(2.5f, RaidOmenMath.practiceDays(2f, 1), 1e-6f);
        assertEquals(4.5f, RaidOmenMath.practiceDays(2f, 5), 1e-6f);
    }

    @Test
    void spoilsNumbers() {
        assertEquals(8, RaidOmenMath.spoilsEmeralds(RaidResult.FLAWLESS, 1));
        assertEquals(20, RaidOmenMath.spoilsEmeralds(RaidResult.FLAWLESS, 5));
        assertEquals(6, RaidOmenMath.spoilsEmeralds(RaidResult.VICTORY, 1));
        assertEquals(4, RaidOmenMath.spoilsEmeralds(RaidResult.COSTLY, 1));
        assertEquals(0, RaidOmenMath.spoilsEmeralds(RaidResult.DEFEAT, 5));

        assertTrue(RaidOmenMath.spoilsDue(Long.MIN_VALUE, 0));
        assertFalse(RaidOmenMath.spoilsDue(10, 12));
        assertTrue(RaidOmenMath.spoilsDue(10, 13));

        assertEquals(0, RaidOmenMath.ironIngots(1));
        assertEquals(8, RaidOmenMath.ironIngots(2));
        assertEquals(14, RaidOmenMath.ironIngots(5));
        assertEquals(0, RaidOmenMath.goldIngots(1));
        assertEquals(4, RaidOmenMath.goldIngots(2));
        assertEquals(7, RaidOmenMath.goldIngots(5));

        assertFalse(RaidOmenMath.enchantedBook(2));
        assertTrue(RaidOmenMath.enchantedBook(3));
        assertFalse(RaidOmenMath.totem(3));
        assertTrue(RaidOmenMath.totem(4));
    }
}
