package com.alex.test.village.economy.away;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AwayDaysTest {

    private static final long DAY = 24_000L;
    private static final long WAKE = 23_200L;
    private static final long END_WORK = 12_167L;
    private static final long BED = 15_300L;

    /** Dawn to end of work, end of work to bed, bed to dawn. */
    private static final long WORK = 12_967L;
    private static final long EVENING = 3_133L;
    private static final long NIGHT = 7_900L;

    private static List<AwayDays.Day> cut(long start, long counted) {
        return AwayDays.cut(start, counted, DAY, WAKE, END_WORK, BED);
    }

    @Test
    void noTimeIsNoDays() {
        assertTrue(cut(5_000L, 0L).isEmpty());
        assertTrue(cut(5_000L, -10L).isEmpty());
    }

    @Test
    void wholeDaysFromDawn() {
        List<AwayDays.Day> days = cut(4 * DAY + WAKE, 3 * DAY);
        assertEquals(3, days.size());
        for (int i = 0; i < 3; i++) {
            AwayDays.Day day = days.get(i);
            assertEquals(i, day.index());
            assertEquals(DAY, day.length());
            assertEquals(WORK, day.workTicks());
            assertEquals(EVENING, day.eveningTicks());
            assertEquals(NIGHT, day.nightTicks());
            // The morning after day 4's dawn is day 5.
            assertEquals(5 + i, day.calendarDay());
        }
    }

    @Test
    void partialFirstAndLastDay() {
        // Fell asleep at 5,000 on day 0, three days counted.
        List<AwayDays.Day> days = cut(5_000L, 3 * DAY);
        assertEquals(4, days.size());

        AwayDays.Day first = days.get(0);
        assertEquals(5_000L, first.start());
        assertEquals(WAKE - 5_000L, first.length());
        assertEquals(END_WORK - 5_000L, first.workTicks());
        assertEquals(EVENING, first.eveningTicks());
        assertEquals(NIGHT, first.nightTicks());
        assertEquals(0, first.calendarDay());

        assertEquals(DAY, days.get(1).length());
        assertEquals(1, days.get(1).calendarDay());
        assertEquals(DAY, days.get(2).length());

        AwayDays.Day last = days.get(3);
        assertEquals(3 * DAY + 5_000L, last.end());
        // Dawn of day 2 to 5,000 on day 3: all work hours.
        assertEquals(DAY - WAKE + 5_000L, last.length());
        assertEquals(last.length(), last.workTicks());
        assertEquals(0L, last.eveningTicks());
        assertEquals(0L, last.nightTicks());
        assertEquals(3, last.calendarDay());
    }

    @Test
    void fellAsleepAtNight() {
        List<AwayDays.Day> days = cut(20_000L, 10_000L);
        assertEquals(2, days.size());
        AwayDays.Day first = days.get(0);
        assertEquals(0L, first.workTicks());
        assertEquals(0L, first.eveningTicks());
        assertEquals(WAKE - 20_000L, first.nightTicks());
        AwayDays.Day second = days.get(1);
        assertEquals(10_000L - (WAKE - 20_000L), second.workTicks());
        assertEquals(1, second.calendarDay());
    }

    @Test
    void partsAddUp() {
        for (long start = 0L; start < DAY; start += 1_700L) {
            long counted = 2 * DAY + 3_333L;
            long total = 0L;
            for (AwayDays.Day day : cut(start, counted)) {
                assertEquals(day.length(), day.workTicks() + day.eveningTicks() + day.nightTicks());
                total += day.length();
            }
            assertEquals(counted, total);
        }
    }
}
