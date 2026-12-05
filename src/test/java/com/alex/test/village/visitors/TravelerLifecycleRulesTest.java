package com.alex.test.village.visitors;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TravelerLifecycleRulesTest {
    @Test
    void organicArrivalsOnlyRollNearSunrise() {
        assertTrue(TravelerLifecycleRules.isBeginningOfDay(0L));
        assertTrue(TravelerLifecycleRules.isBeginningOfDay(1_000L));
        assertTrue(TravelerLifecycleRules.isBeginningOfDay(24_250L));
        assertTrue(!TravelerLifecycleRules.isBeginningOfDay(1_001L));
        assertTrue(!TravelerLifecycleRules.isBeginningOfDay(13_000L));
        assertTrue(!TravelerLifecycleRules.isBeginningOfDay(23_999L));
    }

    @Test
    void foundingVisitsArriveEveryMorning() {
        assertEquals(0.0, TravelerLifecycleRules.merchantChanceForMorning(0, 0, 3));
        assertEquals(1.0, TravelerLifecycleRules.merchantChanceForMorning(1, 0, 3));
        assertEquals(1.0, TravelerLifecycleRules.merchantChanceForMorning(1, 40, 1));
    }

    @Test
    void averageGapIsTheSameAtEverySize() {
        // The purse caps a visit now, so big villages no longer wait longer.
        assertEquals(1.5, expectedMornings(0), 1e-6);
        assertEquals(1.5, expectedMornings(9), 1e-6);
        assertEquals(1.5, expectedMornings(10), 1e-6);
        assertEquals(1.5, expectedMornings(16), 1e-6);
        assertEquals(1.5, expectedMornings(60), 1e-6);
    }

    @Test
    void rollChancesMatchTheTables() {
        assertEquals(0.625, TravelerLifecycleRules.merchantChanceForMorning(1, 0, 0));
        assertEquals(0.70, TravelerLifecycleRules.merchantChanceForMorning(2, 0, 0));
        assertEquals(0.90, TravelerLifecycleRules.merchantChanceForMorning(3, 0, 0));
        assertEquals(0.90, TravelerLifecycleRules.merchantChanceForMorning(9, 0, 0));
        assertEquals(0.625, TravelerLifecycleRules.merchantChanceForMorning(1, 12, 0));
        assertEquals(0.70, TravelerLifecycleRules.merchantChanceForMorning(2, 12, 0));
        assertEquals(0.625, TravelerLifecycleRules.merchantChanceForMorning(1, 20, 0));
        assertEquals(0.90, TravelerLifecycleRules.merchantChanceForMorning(30, 20, 0));
    }

    @Test
    void aSkippedNightKeepsLeaveTimesOfDay() {
        long now = 100_000L;
        // Slept at 7 PM (13,000): 11,000 ticks skipped to sunrise.
        long skipped = 11_000L;
        // A guest who stayed the night, due at 7 AM (1,000), still leaves at 7 AM.
        assertEquals(now + 1_000L, TravelerLifecycleRules.afterSkippedNight(now + 12_000L, now, skipped));
        // One due during the skipped night sets off now.
        assertEquals(now, TravelerLifecycleRules.afterSkippedNight(now + 500L, now, skipped));
        // One already on its way out is left alone.
        assertEquals(now - 50L, TravelerLifecycleRules.afterSkippedNight(now - 50L, now, skipped));
    }

    @Test
    void onlyAForwardJumpOfTheClockCounts() {
        // An ordinary tick: both clocks move by one.
        assertEquals(0L, TravelerLifecycleRules.clockJumpAhead(13_000L, 13_001L, 500L, 501L));
        // /time add 12000 between two ticks.
        assertEquals(12_000L, TravelerLifecycleRules.clockJumpAhead(13_000L, 25_001L, 500L, 501L));
        // The clock turned back, or stopped (daylight cycle off): nothing.
        assertEquals(0L, TravelerLifecycleRules.clockJumpAhead(13_000L, 1_000L, 500L, 501L));
        assertEquals(0L, TravelerLifecycleRules.clockJumpAhead(13_000L, 13_000L, 500L, 900L));
        // Nothing seen yet.
        assertEquals(0L, TravelerLifecycleRules.clockJumpAhead(-1L, 25_000L, -1L, 501L));
    }

    @Test
    void dayIndexFollowsTheDayClock() {
        assertEquals(0L, TravelerLifecycleRules.dayIndex(0L));
        assertEquals(0L, TravelerLifecycleRules.dayIndex(23_999L));
        assertEquals(1L, TravelerLifecycleRules.dayIndex(24_000L));
    }

    /** Mean mornings between visits implied by the per-morning chances. */
    private static double expectedMornings(int villagers) {
        double stillWaiting = 1.0;
        double mean = 0.0;
        for (int morning = 1; morning <= 30 && stillWaiting > 0.0; morning++) {
            double chance = TravelerLifecycleRules.merchantChanceForMorning(morning, villagers, 0);
            mean += morning * stillWaiting * chance;
            stillWaiting *= 1.0 - chance;
        }
        return mean;
    }

    @Test
    void departuresStayNearBedtimeAndAreSpaced() {
        List<Long> departures = new ArrayList<>();
        AtomicInteger offset = new AtomicInteger();
        for (int i = 0; i < 8; i++) {
            long departure = TravelerLifecycleRules.staggeredDeparture(
                    1_000L, 1_000L, departures,
                    bound -> Math.floorMod(offset.getAndAdd(37), bound));
            long clock = Math.floorMod(1_000L + (departure - 1_000L),
                    TravelerLifecycleRules.DAY_TICKS);
            assertTrue(clock >= TravelerLifecycleRules.DEPARTURE_WINDOW_START);
            assertTrue(clock <= TravelerLifecycleRules.DEPARTURE_WINDOW_END
                    + 8 * TravelerLifecycleRules.MIN_DEPARTURE_SPACING_TICKS);
            for (long existing : departures) {
                assertTrue(Math.abs(existing - departure)
                        >= TravelerLifecycleRules.MIN_DEPARTURE_SPACING_TICKS);
            }
            departures.add(departure);
        }
    }

    @Test
    void anAlreadyPassedBedtimeTargetMovesToNextDay() {
        assertEquals(28_500L,
                TravelerLifecycleRules.nextOccurrence(5_000L, 12_500L, 12_000));
    }

    @Test
    void timeCommandJumpAcrossBedtimeTriggersDeparture() {
        assertTrue(TravelerLifecycleRules.crossedDayClock(1_000L, 13_000L, 12_200));
        assertTrue(TravelerLifecycleRules.crossedDayClock(23_900L, 36_300L, 12_200));
        assertTrue(TravelerLifecycleRules.crossedDayClock(50_000L, 13_000L, 12_200));
    }

    @Test
    void reversingTimeDoesNotPretendBedtimeWasCrossed() {
        assertTrue(!TravelerLifecycleRules.crossedDayClock(50_000L, 1_000L, 12_200));
    }

    @Test
    void settingTheClockLaterInTheSameDayIsNotAMorningPassing() {
        // 3 PM on day 4 to 4:30 PM on day 0: the clock moved on, the day number back.
        assertTrue(!TravelerLifecycleRules.crossedDayClock(4L * 24_000L + 9_000L, 10_500L, 1_000));
        // A guest leaving tomorrow morning stays when the clock is turned back to the evening.
        assertTrue(!TravelerLifecycleRules.crossedDayClock(20_000L, 14_000L, 1_000));
        // An evening leave time still comes due that way.
        assertTrue(TravelerLifecycleRules.crossedDayClock(20_000L, 14_000L, 12_200));
    }

    @Test
    void nobodyArrivesFromTwoInTheAfternoonUntilMidnight() {
        assertTrue(!TravelerLifecycleRules.isTooLateToArrive(7_999L));
        assertTrue(TravelerLifecycleRules.isTooLateToArrive(8_000L));
        assertTrue(TravelerLifecycleRules.isTooLateToArrive(13_000L));
        assertTrue(TravelerLifecycleRules.isTooLateToArrive(23_999L));
        assertTrue(!TravelerLifecycleRules.isTooLateToArrive(5L * 24_000L + 1_000L));
    }

    @Test
    void laterArrivalsStayLonger() {
        // Without guest beds: 6 to 8 AM is 70% dusk, 18% evening, 12% night.
        assertEquals(TravelerLifecycleRules.StayPlan.DUSK, TravelerLifecycleRules.rollStayPlan(500L, false, 0.69));
        assertEquals(TravelerLifecycleRules.StayPlan.EVENING, TravelerLifecycleRules.rollStayPlan(500L, false, 0.87));
        assertEquals(TravelerLifecycleRules.StayPlan.NIGHT, TravelerLifecycleRules.rollStayPlan(500L, false, 0.89));
        // 10 AM to noon never leaves at dusk; after noon with guest beds always stays.
        assertEquals(TravelerLifecycleRules.StayPlan.EVENING, TravelerLifecycleRules.rollStayPlan(5_000L, false, 0.0));
        assertEquals(TravelerLifecycleRules.StayPlan.NIGHT, TravelerLifecycleRules.rollStayPlan(7_000L, true, 0.0));
    }

    @Test
    void aNightGuestLeavesTheNextMorning() {
        long now = 100_000L;
        long dayTime = 3L * 24_000L + 1_000L; // 7 AM
        TravelerLifecycleRules.Departure night = TravelerLifecycleRules.departureFor(
                TravelerLifecycleRules.StayPlan.NIGHT, now, dayTime, List.of(), bound -> bound - 1);
        assertEquals(now + 23_000L + TravelerLifecycleRules.MORNING_LEAVE_SPREAD, night.gameTime());
        assertTrue(TravelerLifecycleRules.staysPastSunrise(night.gameTime(), now, dayTime));
        assertTrue(TravelerLifecycleRules.leavesAfterTonight(night.gameTime(), now, dayTime));

        TravelerLifecycleRules.Departure evening = TravelerLifecycleRules.departureFor(
                TravelerLifecycleRules.StayPlan.EVENING, now, dayTime, List.of(), bound -> 0);
        assertEquals(TravelerLifecycleRules.EVENING_LEAVE_START, evening.dayClock());
        assertTrue(!TravelerLifecycleRules.staysPastSunrise(evening.gameTime(), now, dayTime));
    }

    @Test
    void aTravelerDueDuringASkippedNightSetsOff() {
        // Skipped 12,000 ticks from 13,000; leave times are 11,500 to 13,500.
        assertTrue(TravelerLifecycleRules.dueDuringSkippedNight(100_500L, 100_000L, 12_000L));
        // Already walking out: nothing to change.
        assertTrue(!TravelerLifecycleRules.dueDuringSkippedNight(99_000L, 100_000L, 12_000L));
        // Came at night and due the next evening: keeps its day.
        assertTrue(!TravelerLifecycleRules.dueDuringSkippedNight(123_000L, 100_000L, 12_000L));
    }
}
