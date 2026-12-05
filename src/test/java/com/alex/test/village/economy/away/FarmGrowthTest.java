package com.alex.test.village.economy.away;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FarmGrowthTest {

    @Test
    void randomTicksADayAtTheDefaultSpeed() {
        // 24000 ticks x 3 / 4096 = about 17.6 random ticks a block a day.
        assertEquals(17.578, FarmGrowth.randomTicks(24_000L, 3), 0.001);
        assertEquals(0.0, FarmGrowth.randomTicks(24_000L, 0), 1e-9);
        assertEquals(0.0, FarmGrowth.randomTicks(-5L, 3), 1e-9);
    }

    @Test
    void cropChanceIsVanillas() {
        // A full wet field of one crop: speed 5, one in 6.
        assertEquals(1.0 / 6.0, FarmGrowth.cropChance(5f), 1e-9);
        // Dry farmland alone: speed 2, one in 13.
        assertEquals(1.0 / 13.0, FarmGrowth.cropChance(2f), 1e-9);
        assertEquals(0.0, FarmGrowth.cropChance(0f), 1e-9);
    }

    @Test
    void wheatInAWetFieldRipensInAboutTwoAndAHalfDays() {
        double perDay = FarmGrowth.randomTicks(24_000L, 3) * FarmGrowth.cropChance(5f);
        double carry = 0.0;
        int age = 0;
        int days = 0;
        while (age < 7) {
            FarmGrowth.Step step = FarmGrowth.step(carry, perDay, 7 - age);
            age += step.stages();
            carry = step.carry();
            days++;
        }
        assertEquals(3, days);
        assertEquals(7, age);
    }

    @Test
    void stepKeepsTheFractionAndStopsAtTheTop() {
        FarmGrowth.Step step = FarmGrowth.step(0.5, 2.75, 10);
        assertEquals(3, step.stages());
        assertEquals(0.25, step.carry(), 1e-9);
        FarmGrowth.Step full = FarmGrowth.step(0.5, 9.0, 2);
        assertEquals(2, full.stages());
        assertTrue(full.carry() < 1.0);
        FarmGrowth.Step none = FarmGrowth.step(0.4, 3.0, 0);
        assertEquals(0, none.stages());
        assertTrue(none.carry() < 1.0);
    }

    @Test
    void startCarryIsRepeatableAndInRange() {
        for (long key = -500; key < 500; key += 7) {
            double carry = FarmGrowth.startCarry(key);
            assertTrue(carry >= 0.0 && carry < 1.0, "carry " + carry);
            assertEquals(carry, FarmGrowth.startCarry(key), 0.0);
        }
    }

    @Test
    void stemFruitNeedsAnOpenSide() {
        assertEquals(0, FarmGrowth.stemFruit(0.9, 100.0, 0).stages());
        // One open side: a fruit on a quarter of the tries.
        assertEquals(1, FarmGrowth.stemFruit(0.0, 4.0, 1).stages());
        assertEquals(0, FarmGrowth.stemFruit(0.0, 3.9, 1).stages());
        // Never two fruits at once.
        assertEquals(1, FarmGrowth.stemFruit(0.0, 40.0, 4).stages());
    }

    @Test
    void caneGrowsABlockEverySixteenRandomTicksUpToThree() {
        assertArrayEquals(new int[] { 2, 0 }, FarmGrowth.cane(1, 0, 16, 2));
        assertArrayEquals(new int[] { 1, 15 }, FarmGrowth.cane(1, 0, 15, 2));
        assertArrayEquals(new int[] { 3, 0 }, FarmGrowth.cane(1, 0, 100, 5));
        // Something above it: no room, no growth, no ageing.
        assertArrayEquals(new int[] { 1, 4 }, FarmGrowth.cane(1, 4, 50, 0));
        // An old top half way there.
        assertArrayEquals(new int[] { 2, 2 }, FarmGrowth.cane(1, 10, 8, 2));
    }
}
