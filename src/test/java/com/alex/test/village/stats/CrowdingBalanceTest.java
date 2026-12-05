package com.alex.test.village.stats;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrowdingBalanceTest {

    @Test
    void aVillagerAloneIsNeverCrowded() {
        assertEquals(0f, CrowdingBalance.penalty(4f, 1));
        assertFalse(CrowdingBalance.isCrowded(4f, 1));
        assertTrue(CrowdingBalance.isCrowded(8f, 2));
    }

    @Test
    void everyRoomFitsAtLeastOne() {
        assertEquals(0, CrowdingBalance.fits(0f));
        assertEquals(1, CrowdingBalance.fits(5f));
        assertEquals(1, CrowdingBalance.fits(23.5f));
        assertEquals(2, CrowdingBalance.fits(24f));
        assertEquals(5, CrowdingBalance.fits(60f));
    }

    @Test
    void crowdedExactlyWhenMoreAreInsideThanFit() {
        for (int halves = 1; halves <= 200; halves++) {
            float space = halves / 2f;
            int fits = CrowdingBalance.fits(space);
            for (int bodies = 1; bodies <= 12; bodies++) {
                assertEquals(bodies > fits, CrowdingBalance.isCrowded(space, bodies),
                        "space " + space + ", " + bodies + " inside");
            }
        }
    }

    @Test
    void thePenaltyGrowsToItsWorstAtSixTilesEach() {
        assertEquals(0f, CrowdingBalance.penalty(24f, 2));
        assertEquals(2.5f, CrowdingBalance.penalty(18f, 2), 1e-4f);
        assertEquals(CrowdingBalance.MAX_PENALTY, CrowdingBalance.penalty(12f, 2), 1e-4f);
        assertEquals(CrowdingBalance.MAX_PENALTY, CrowdingBalance.penalty(4f, 2), 1e-4f);
    }
}
