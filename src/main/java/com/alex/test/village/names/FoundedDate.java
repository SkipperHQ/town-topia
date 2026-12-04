package com.alex.test.village.names;

import com.alex.test.Tr;
import net.minecraft.network.chat.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/**
 * A village's founding date in words, in real-life days: "Founded on the 11th of November 2026. 19 days old."
 * Read on the player's computer (its own time zone) for the Overview, and on the server for {@code /village founded}.
 */
public final class FoundedDate {

    private static final String[] MONTHS = {"January", "February", "March", "April", "May", "June", "July",
            "August", "September", "October", "November", "December"};

    private FoundedDate() {}

    public static LocalDate dateOf(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /** Whole days from the founding day to today; 0 on the day itself. */
    public static long daysOld(long millis) {
        return Math.max(0, ChronoUnit.DAYS.between(dateOf(millis), LocalDate.now()));
    }

    /** "the 11th of November 2026". */
    public static Component date(long millis) {
        LocalDate day = dateOf(millis);
        int month = day.getMonthValue();
        return Tr.c("village.dynamicvillages.founded.date", "the %1$s of %2$s %3$s",
                ordinal(day.getDayOfMonth()),
                // A key made at run time: not through Tr, whose keys must be literals for
                // tools/i18n/UpdateLang (the 12 month keys are already in en_us.json).
                Component.translatableWithFallback("village.dynamicvillages.month." + month, MONTHS[month - 1]),
                String.valueOf(day.getYear()));
    }

    /** "19 days old", "1 day old", "Founded today". */
    public static Component age(long millis) {
        long days = daysOld(millis);
        if (days == 0) return Tr.c("village.dynamicvillages.founded.today", "Founded today");
        return days == 1 ? Tr.c("village.dynamicvillages.founded.one_day", "1 day old")
                : Tr.c("village.dynamicvillages.founded.days", "%s days old", days);
    }

    /**
     * "Founded on the 11th of November 2026. 19 days old." or, before anyone has claimed or founded it,
     * "Not founded yet: nobody has claimed it."
     */
    public static Component line(long millis) {
        if (millis <= 0) return Tr.c("village.dynamicvillages.founded.none", "Not founded yet: nobody has claimed it.");
        if (daysOld(millis) == 0) {
            return Tr.c("village.dynamicvillages.founded.line_today", "Founded on %s. Founded today.", date(millis));
        }
        return Tr.c("village.dynamicvillages.founded.line", "Founded on %1$s. %2$s.", date(millis), age(millis));
    }

    /** 1st, 2nd, 3rd, 4th ... 11th, 12th, 13th ... 21st. */
    static String ordinal(int day) {
        int lastTwo = day % 100;
        String suffix = lastTwo >= 11 && lastTwo <= 13 ? "th" : switch (day % 10) {
            case 1 -> "st";
            case 2 -> "nd";
            case 3 -> "rd";
            default -> "th";
        };
        return day + suffix;
    }
}
