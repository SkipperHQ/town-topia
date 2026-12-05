package com.alex.test.village.stats;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WellbeingBalanceTest {
    @Test
    void aRestedVillagerCanUseNearlyAllOfDaylight() {
        // Personality fatigue is 0.8–0.9; test both ends of that range.
        for (float fatigue : new float[]{0.8f, 0.9f}) {
            float afterTenThousand = 75f - 10_000f * WellbeingBalance.workDrain(fatigue);
            float afterTwelveThousand = 75f - 12_000f * WellbeingBalance.workDrain(fatigue);
            assertTrue(afterTenThousand > 25f);
            assertTrue(afterTwelveThousand >= 20f && afterTwelveThousand <= 30f);

            float rested = afterTwelveThousand;
            for (int tick = 0; tick < 8_000; tick++) {
                rested = WellbeingBalance.recover(rested, true);
            }
            assertEquals(75f, rested, 0.01f);
        }
    }

    @Test
    void migrationDoesNotEraseTheWorseOldNeed() {
        assertEquals(77.5f, WellbeingBalance.migrate(70f, 100f), 0.001f);
        assertEquals(40f, WellbeingBalance.migrate(20f, 100f), 0.001f);
        assertEquals(32.5f, WellbeingBalance.migrate(70f, 20f), 0.001f);
    }
}
