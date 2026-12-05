package com.alex.test.village.villagers.blacksmith;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BlacksmithBalanceTest {

    /** Busy days at the forge, learning at 1x, to reach {@code level}. */
    private static double daysTo(int level) {
        return BlacksmithBalance.experienceForLevel(level)
                / (BlacksmithBalance.EXPERIENCE_PER_POINT * BlacksmithBalance.FULL_DAY_POINTS);
    }

    @Test
    void levelOneHundredTakesEightyBusyDays() {
        assertEquals(80.0, daysTo(100), 0.01);
    }

    @Test
    void aBusyDayIsSixIronTools() {
        assertEquals(BlacksmithBalance.FULL_DAY_POINTS, 6 * BlacksmithBalance.craftPoints(2), 0.001);
    }
}
