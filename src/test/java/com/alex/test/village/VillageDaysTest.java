package com.alex.test.village;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VillageDaysTest {

    private static final long DAY = VillageDays.DAY_TICKS;

    @Test
    void anUntouchedWorldKeepsMinecraftsDays() {
        VillageDays days = new VillageDays();
        days.observe(5 * DAY + 3_000, 1_000);
        days.observe(5 * DAY + 3_001, 1_001);
        assertEquals(5, days.day(5 * DAY + 3_001));
        assertEquals(VillageDays.NO_SKIP, days.observe(6 * DAY, 22_000));
        assertEquals(6, days.day(6 * DAY));
        assertEquals(0, days.ticksIntoToday(22_000));
    }

    @Test
    void sleepingMovesToTheNextDay() {
        VillageDays days = new VillageDays();
        days.observe(13_000, 0);
        assertEquals(VillageDays.NO_SKIP, days.observe(DAY, 1));
        assertEquals(1, days.day(DAY));
    }

    @Test
    void timeSetDayAtNightIsANewMorning() {
        VillageDays days = new VillageDays();
        days.observe(14_000, 0);
        long skipped = days.observe(1_000, 1);
        assertEquals(DAY - 14_000 + 1_000, skipped);
        assertEquals(1, days.day(1_000));
        assertEquals(0, days.ticksIntoToday(1));
        // The time of day stays the world's own.
        assertEquals(1_000, Math.floorMod(days.toVillageTime(1_000), DAY));
    }

    @Test
    void skippingEveryNightWithTimeSetDayKeepsCounting() {
        VillageDays days = new VillageDays();
        days.observe(14_000, 0);
        long game = 1;
        for (int night = 1; night <= 3; night++) {
            assertTrue(days.observe(1_000, game) > 0);
            assertEquals(night, days.day(1_000));
            game += 13_000;
            days.observe(14_000, game);
            game++;
        }
    }

    @Test
    void aMatureWorldSetBackToDayZeroStillMovesForward() {
        VillageDays days = new VillageDays();
        days.observe(50 * DAY + 14_000, 0);
        assertTrue(days.observe(1_000, 1) > 0);
        assertEquals(51, days.day(1_000));
    }

    @Test
    void aSmallTurnBackInTheMorningIsTheSameDay() {
        VillageDays days = new VillageDays();
        days.observe(3_000, 50_000);
        assertEquals(VillageDays.NO_SKIP, days.observe(1_000, 50_001));
        assertEquals(0, days.day(1_000));
    }

    @Test
    void aTurnBackFromTheAfternoonNeedsMostOfADayPlayed() {
        VillageDays days = new VillageDays();
        days.observe(1_000, 0);
        days.observe(6_000, 5_000);
        days.observe(1_000, 5_001);           // noon back to morning: 6,001 played
        assertEquals(0, days.day(1_000));
        days.observe(11_000, 15_001);
        // Late afternoon back to morning after 16,002 played: a new day, but no
        // night was skipped.
        assertEquals(VillageDays.NO_SKIP, days.observe(1_000, 15_002));
        assertEquals(1, days.day(1_000));
    }

    @Test
    void flickingToNightAndBackRightAwayDoesNotRushTheDays() {
        VillageDays days = new VillageDays();
        days.observe(14_000, 0);
        days.observe(1_000, 1);               // day 1 begins
        days.observe(13_000, 101);            // /time set night
        assertEquals(VillageDays.NO_SKIP, days.observe(1_000, 201));
        assertEquals(1, days.day(1_000));
    }

    @Test
    void aStoppedClockMovesOnAfterAFullDayOfPlay() {
        VillageDays days = new VillageDays();
        days.observe(6_000, 0);
        for (long game = 1; game < DAY; game++) days.observe(6_000, game);
        assertEquals(0, days.day(6_000));
        days.observe(6_000, DAY);
        assertEquals(1, days.day(6_000));
        assertEquals(0, days.ticksIntoToday(DAY));
    }

    @Test
    void aCommandBlockHoldingTheTimeCountsAsAStoppedClock() {
        VillageDays days = new VillageDays();
        days.observe(1_000, 0);
        for (long game = 1; game < DAY; game++) {
            assertEquals(VillageDays.NO_SKIP, days.observe(game % 2 == 1 ? 1_001 : 1_000, game));
        }
        assertEquals(0, days.day(1_000));
        days.observe(1_000, DAY);
        assertEquals(1, days.day(1_000));
    }

    @Test
    void aSlowClockIsNotAStoppedOne() {
        VillageDays days = new VillageDays();
        days.observe(1_000, 0);
        for (long game = 1; game <= 30_000; game++) days.observe(1_000 + game / 5, game);
        assertEquals(0, days.day(7_000));
    }

    @Test
    void aSavedCalendarCarriesOn() {
        VillageDays saved = new VillageDays();
        saved.observe(14_000, 0);
        saved.observe(1_000, 1);
        VillageDays loaded = new VillageDays();
        loaded.restore(saved.offset(), saved.dayStartGameTime(), saved.stillSinceGameTime(),
                saved.stillSinceVillageTime(), saved.furthestVillageTime(), saved.run());
        loaded.observe(1_500, 501);
        assertEquals(1, loaded.day(1_500));
        assertEquals(500, loaded.ticksIntoToday(501));
    }

    @Test
    void theDayNeverGoesBackBeforeTheClockIsLookedAt() {
        VillageDays days = new VillageDays();
        days.observe(7 * DAY + 13_000, 0);
        // A command block sets the clock mid-tick; the calendar sees it next tick.
        assertEquals(7, days.day(1_000));
        assertEquals(7 * DAY + 1_000, days.toVillageTime(1_000));
        days.observe(1_000, 1);
        assertEquals(8, days.day(1_000));
    }

    @Test
    void aVerySlowClockIsNotAStoppedOne() {
        VillageDays days = new VillageDays();
        days.observe(1_000, 0);
        // Twenty times slower than Minecraft's clock.
        for (long game = 1; game <= 30_000; game++) days.observe(1_000 + game / 20, game);
        assertEquals(0, days.day(2_500));
    }

    @Test
    void oneTurnBackFromTheAfternoonDoesNotAddADay() {
        VillageDays days = new VillageDays();
        days.observe(0, 0);
        for (long t = 1; t <= 6_000; t++) days.observe(t, t);
        days.observe(1_000, 6_001);           // back to morning after 6,000 played: same day
        long game = 6_001;
        for (long clock = 1_001; clock < DAY; clock++) {
            days.observe(clock, ++game);
            assertEquals(0, days.day(clock));
        }
        days.observe(DAY, ++game);
        assertEquals(1, days.day(DAY));
    }

    @Test
    void smallTurnBacksOverAndOverStillMakeANewDay() {
        VillageDays days = new VillageDays();
        days.observe(1_000, 0);
        long game = 0;
        long clock = 1_000;
        // The clock runs to 2,000, then is put back to 1,000: too small a turn
        // back to count, and too much movement for a stopped clock.
        while (game < 2 * DAY && days.day(clock) == 0) {
            clock = clock >= 2_000 ? 1_000 : clock + 1;
            days.observe(clock, ++game);
        }
        assertEquals(1, days.day(clock));
        assertTrue(game < DAY);
    }

    @Test
    void aClockHeldAtNightByTurningItBackMovesOnAfterTwoDaysOfRunning() {
        VillageDays days = new VillageDays();
        days.observe(18_000, 0);
        long game = 0;
        long clock = 18_000;
        // Midnight to 22,000, then back to midnight: never daytime again.
        while (game < 3 * DAY && days.day(clock) == 0) {
            clock = clock >= 22_000 ? 18_000 : clock + 1;
            days.observe(clock, ++game);
        }
        assertEquals(1, days.day(clock));
        assertTrue(game > DAY);
    }
}
