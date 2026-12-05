package com.alex.test.village.brain;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisitRulesTest {

    @Test
    void aHostNeedsTimeForTheWalkTheVisitOrAChatAndAMargin() {
        // 20 blocks: 100 + 140 walk; a 400-tick visit is shorter than a visit chat.
        long needed = 240 + VisitRules.VISIT_CHAT_TICKS + VisitRules.HOST_MARGIN_TICKS;
        assertTrue(VisitRules.hostHasTime(needed, 20, 400));
        assertFalse(VisitRules.hostHasTime(needed - 1, 20, 400));
        // A long visit decides instead of the chat.
        assertTrue(VisitRules.hostHasTime(240 + 900 + 200, 20, 900));
        assertFalse(VisitRules.hostHasTime(240 + 900 + 199, 20, 900));
        // An early sleeper about to go to bed, or a host with nothing left, never qualifies.
        assertFalse(VisitRules.hostHasTime(150, 5, 400));
        assertFalse(VisitRules.hostHasTime(0, 0, 400));
    }

    @Test
    void guestsSpreadOverTheLeastBusyHouses() {
        // House 1 already has a guest: never picked while 0 and 2 are empty.
        Set<Integer> picked = new HashSet<>();
        for (int roll = 0; roll < 100; roll++) {
            int i = VisitRules.pickHost(List.of(0, 1, 0), roll);
            assertTrue(i == 0 || i == 2);
            picked.add(i);
            assertEquals(i, VisitRules.pickHost(List.of(0, 1, 0), roll), "stable for the same roll");
        }
        assertEquals(Set.of(0, 2), picked);
        assertEquals(-1, VisitRules.pickHost(List.of(), 3));
        assertEquals(1, VisitRules.pickHost(List.of(2, 1, 3), 99));
    }

    @Test
    void welcomesAreAMixSoTheDoorSceneIsNotEveryVisit() {
        Map<VisitRules.Welcome, Integer> counts = new EnumMap<>(VisitRules.Welcome.class);
        for (int roll = 0; roll < 100; roll++) counts.merge(VisitRules.welcome(roll), 1, Integer::sum);
        assertEquals(35, counts.get(VisitRules.Welcome.KNOCK));
        assertEquals(25, counts.get(VisitRules.Welcome.AT_DOOR));
        assertEquals(25, counts.get(VisitRules.Welcome.WAVE_FROM_INSIDE));
        assertEquals(15, counts.get(VisitRules.Welcome.WALK_IN));
    }

    @Test
    void seeingOutAndSnacksAreOccasional() {
        int seeOut = 0, snack = 0;
        for (int roll = 0; roll < 100; roll++) {
            if (VisitRules.seeOut(roll)) seeOut++;
            if (VisitRules.snack(roll, true)) snack++;
            assertFalse(VisitRules.snack(roll, false), "no food, no snack");
        }
        assertEquals(30, seeOut);
        assertEquals(25, snack);
    }
}
