package com.alex.test.village.economy.away;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AwayHungerTest {

    @Test
    void drainsInAStraightLine() {
        AwayHunger.Drain drain = AwayHunger.drain(80f, 0.01f, 1_000L, 25f);
        assertEquals(70f, drain.hunger(), 0.001f);
        assertEquals(0L, drain.zeroTicks());
        assertEquals(0L, drain.belowTicks());
    }

    @Test
    void countsTimeAtZeroAndBelowTheLine() {
        // 30 hunger at 0.01 a tick: under 25 after 500 ticks, at 0 after 3,000.
        AwayHunger.Drain drain = AwayHunger.drain(30f, 0.01f, 5_000L, 25f);
        assertEquals(0f, drain.hunger(), 0.001f);
        assertEquals(2_000L, drain.zeroTicks());
        assertEquals(4_500L, drain.belowTicks());
    }

    @Test
    void alreadyStarving() {
        AwayHunger.Drain drain = AwayHunger.drain(0f, 0.01f, 400L, 25f);
        assertEquals(0f, drain.hunger(), 0.001f);
        assertEquals(400L, drain.zeroTicks());
        assertEquals(400L, drain.belowTicks());
    }

    @Test
    void starvingHitsCarryTheClock() {
        // Away on Normal: a hit every 400 ticks.
        AwayHunger.Starve first = AwayHunger.starve(0L, 1_000L, 400);
        assertEquals(2, first.hits());
        assertEquals(200L, first.timer());
        AwayHunger.Starve second = AwayHunger.starve(first.timer(), 200L, 400);
        assertEquals(1, second.hits());
        assertEquals(0L, second.timer());
    }

    @Test
    void aDayAtZeroOnNormal() {
        // 24,000 ticks at hunger 0, a hit every 400: 60 hits, twice a 30 health villager.
        assertEquals(60, AwayHunger.starve(0L, 24_000L, 400).hits());
    }

    @Test
    void noHitsWithoutTimeAtZero() {
        AwayHunger.Starve starve = AwayHunger.starve(150L, 0L, 400);
        assertEquals(0, starve.hits());
        assertEquals(150L, starve.timer());
    }
}
