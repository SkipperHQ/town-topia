package com.alex.test.village.visitors;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NomadSpawnManagerTest {
    @Test
    void baseChanceUsesEveryBand() {
        assertChance(0, 0, .65); assertChance(5, 0, .65);
        assertChance(6, 0, .45); assertChance(10, 0, .45);
        assertChance(11, 0, .20); assertChance(15, 0, .20);
        assertChance(16, 0, .15); assertChance(100, 0, .15);
    }

    @Test
    void failedMorningsClimbByBandStepAndCap() {
        assertChance(5, 1, .90); assertChance(5, 2, 1.0);
        assertChance(10, 1, .65); assertChance(10, 2, .85); assertChance(10, 3, 1.0);
        assertChance(15, 3, .50); assertChance(15, 8, 1.0);
        assertChance(16, 1, .23); assertChance(16, 10, .95); assertChance(16, 11, 1.0);
    }

    @Test
    void quietMorningHalvesBaseThenAddsFive() {
        assertEquals(.325, NomadSpawnRules.arrivalChance(5, 0, true, false), 1e-9);
        assertEquals(.70, NomadSpawnRules.arrivalChance(5, 0, false, true), 1e-9);
        assertEquals(.95, NomadSpawnRules.arrivalChance(5, 1, false, true), 1e-9);
        assertEquals(.075, NomadSpawnRules.arrivalChance(16, 4, true, false), 1e-9);
    }

    @Test
    void groupChanceOnlyClimbsForHugeVillages() {
        assertEquals(.60, NomadSpawnRules.groupChance(5, 3), 1e-9);
        assertEquals(.50, NomadSpawnRules.groupChance(10, 3), 1e-9);
        assertEquals(.55, NomadSpawnRules.groupChance(15, 3), 1e-9);
        assertEquals(.41, NomadSpawnRules.groupChance(16, 3), 1e-9);
    }

    @Test
    void groupSizeStopsAtFirstMiss() { assertGroup(2, .5, 5, .1, .9, .1); }

    @Test
    void groupSizeStopsAtCap() {
        assertGroup(2, .6, NomadSpawnRules.maxGroup(5), .1, .1, .1);
        assertGroup(5, .35, NomadSpawnRules.maxGroup(16), .1, .1, .1, .1, .1);
    }

    @Test
    void groupAlwaysHasOneMember() { assertGroup(1, .6, 2, .99); }

    private static void assertChance(int population, int failed, double expected) {
        assertEquals(expected, NomadSpawnRules.arrivalChance(population, failed, false, false), 1e-9);
    }

    private static void assertGroup(int expected, double chance, int max, double... values) {
        Deque<Double> rolls = new ArrayDeque<>();
        for (double value : values) rolls.add(value);
        assertEquals(expected, NomadSpawnRules.rollGroupSize(chance, max, rolls::removeFirst));
    }
}
