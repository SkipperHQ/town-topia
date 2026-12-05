package com.alex.test.village.raid;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RaidScheduleTest {

    @Test
    void firstRaidComesEightDaysAfterRaidsFirstSawTheVillage() {
        RaidSchedule schedule = new RaidSchedule();
        schedule.observe(100);
        assertFalse(schedule.isDue(100, RaidFrequency.NORMAL));
        assertFalse(schedule.isDue(107, RaidFrequency.NORMAL));
        assertTrue(schedule.isDue(108, RaidFrequency.NORMAL));
        assertTrue(schedule.isDue(120, RaidFrequency.NORMAL));
    }

    @Test
    void observeKeepsTheFirstDay() {
        RaidSchedule schedule = new RaidSchedule();
        schedule.observe(10);
        schedule.observe(30);
        assertEquals(10, schedule.firstDay());
    }

    @Test
    void offIsNeverDue() {
        RaidSchedule schedule = new RaidSchedule();
        schedule.observe(0);
        assertFalse(schedule.isDue(500, RaidFrequency.OFF));
    }

    @Test
    void notDueBeforeAnyDayWasObserved() {
        assertFalse(new RaidSchedule().isDue(500, RaidFrequency.OFTEN));
    }

    @Test
    void gapsFollowTheFrequency() {
        Random rng = new Random(1);
        for (int i = 0; i < 200; i++) {
            int rare = RaidSchedule.gapDays(RaidFrequency.RARE, 1, rng);
            int normal = RaidSchedule.gapDays(RaidFrequency.NORMAL, 1, rng);
            int often = RaidSchedule.gapDays(RaidFrequency.OFTEN, 1, rng);
            assertTrue(rare >= 9 && rare <= 14, "rare " + rare);
            assertTrue(normal >= 5 && normal <= 8, "normal " + normal);
            assertTrue(often >= 3 && often <= 5, "often " + often);
        }
    }

    @Test
    void biggerVillagesAreRaidedSoonerButNeverUnderThreeDays() {
        Random rng = new Random(2);
        for (int i = 0; i < 200; i++) {
            int tier2 = RaidSchedule.gapDays(RaidFrequency.NORMAL, 2, rng);
            int tier3 = RaidSchedule.gapDays(RaidFrequency.NORMAL, 3, rng);
            int often3 = RaidSchedule.gapDays(RaidFrequency.OFTEN, 3, rng);
            assertTrue(tier2 >= 4 && tier2 <= 7, "tier2 " + tier2);
            assertTrue(tier3 >= 3 && tier3 <= 6, "tier3 " + tier3);
            assertEquals(3, often3);
        }
    }

    @Test
    void defeatAddsTwoDaysOfGrace() {
        RaidSchedule won = new RaidSchedule();
        RaidSchedule lost = new RaidSchedule();
        won.observe(0);
        lost.observe(0);
        won.scheduleAfter(50, RaidFrequency.NORMAL, 1, false, new Random(7));
        lost.scheduleAfter(50, RaidFrequency.NORMAL, 1, true, new Random(7));
        assertEquals(won.nextRaidDay() + 2, lost.nextRaidDay());
    }

    @Test
    void scheduleWhileOffUsesNormalGaps() {
        RaidSchedule schedule = new RaidSchedule();
        schedule.observe(0);
        schedule.scheduleAfter(20, RaidFrequency.OFF, 1, false, new Random(3));
        assertTrue(schedule.nextRaidDay() >= 25 && schedule.nextRaidDay() <= 28);
    }

    @Test
    void restoreKeepsSavedDays() {
        RaidSchedule schedule = new RaidSchedule();
        schedule.restore(4, 40);
        assertEquals(4, schedule.firstDay());
        assertEquals(40, schedule.nextRaidDay());
        assertTrue(schedule.isDue(40, RaidFrequency.RARE));
        assertFalse(schedule.isDue(39, RaidFrequency.RARE));
    }
}
