package com.alex.test.village.raid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RaidMathTest {

    @Test
    void threatAddsVillagersWealthAndFame() {
        assertEquals(19, RaidMath.threat(10, 300, 10));
        assertEquals(7, RaidMath.threat(7, 0, 0));
    }

    @Test
    void wealthNeverCountsMoreThanTheVillagers() {
        assertEquals(30 + 30 + 8, RaidMath.threat(30, 5000, 40));
        assertEquals(2 + 2, RaidMath.threat(2, 100_000, 0));
    }

    @Test
    void fameIsClampedToZeroToHundred() {
        assertEquals(5 + 20, RaidMath.threat(5, 0, 500));
        assertEquals(5, RaidMath.threat(5, 0, -40));
    }

    @Test
    void defenseCountsEachDefenderAndItsLevel() {
        assertEquals(6.8, RaidMath.defense(2, 20, 0, 0, 0, 0, 0), 1e-9);
        assertEquals(53.9, RaidMath.defense(6, 240, 1, 30, 4, 120, 1), 1e-9);
        assertEquals(0.0, RaidMath.defense(0, 0, 0, 0, 0, 0, 0), 1e-9);
    }

    @Test
    void budgetIsCappedByDefense() {
        assertEquals(9, RaidMath.budget(19, 6.8, 1.0));
        assertEquals(68, RaidMath.budget(68, 53.9, 1.0));
    }

    @Test
    void undefendedVillageGetsOnlyASmallRaid() {
        assertEquals(6, RaidMath.budget(40, 0, 1.0));
        assertEquals(4, RaidMath.budget(1, 0, 1.0));
    }

    @Test
    void budgetNeverDropsBelowFour() {
        assertEquals(4, RaidMath.budget(2, 30, 0.7));
    }

    @Test
    void difficultyScalesTheBudget() {
        assertEquals(14, RaidMath.budget(20, 100, 0.7));
        assertEquals(26, RaidMath.budget(20, 100, 1.3));
    }

    @Test
    void tiersFollowThreat() {
        assertEquals(1, RaidMath.tier(14));
        assertEquals(2, RaidMath.tier(15));
        assertEquals(2, RaidMath.tier(35));
        assertEquals(3, RaidMath.tier(36));
    }

    @Test
    void sizeWordComparesBudgetWithDefense() {
        assertEquals("a small band", RaidMath.sizeWord(5, 10));
        assertEquals("a band your guards can match", RaidMath.sizeWord(10, 10));
        assertEquals("a dangerous band", RaidMath.sizeWord(12, 10));
        assertEquals("a small band, and no guards to stop it", RaidMath.sizeWord(6, 0));
    }
}
