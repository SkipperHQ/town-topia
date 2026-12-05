package com.alex.test.village.villagers.supplies;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CarryReserveTest {

    private static final int FOOD_TARGET = 16;

    /** Keeps what the deposit loop keeps, stack by stack, and returns the total kept. */
    private static int keptAcross(int target, int... stacks) {
        int kept = 0;
        for (int stack : stacks) kept += CarryReserve.toKeep(stack, kept, target);
        return kept;
    }

    @Test
    void theFoodReserveIsExactWhateverTheStacks() {
        // The old rule kept whole stacks until the count passed 16: 10 + 64 = 74 kept.
        assertEquals(16, keptAcross(FOOD_TARGET, 10, 64));
        assertEquals(16, keptAcross(FOOD_TARGET, 64));
        assertEquals(16, keptAcross(FOOD_TARGET, 15, 1, 1, 64));
        assertEquals(9,  keptAcross(FOOD_TARGET, 4, 5));
        assertEquals(0,  keptAcross(FOOD_TARGET));
    }

    @Test
    void thePartOfAStackAboveTheReserveIsDeposited() {
        assertEquals(6, CarryReserve.toKeep(64, 10, FOOD_TARGET));   // 58 of the 64 go to storage
        assertEquals(0, CarryReserve.toKeep(5, 16, FOOD_TARGET));
        assertEquals(0, CarryReserve.toKeep(5, 40, FOOD_TARGET));
        assertEquals(0, CarryReserve.toKeep(0, 0, FOOD_TARGET));
    }

    @Test
    void seedsAreReservedPerCropType() {
        // As FarmerInventory.plantingReserveToKeep does: one counter per crop.
        int perCrop = 9;
        Map<String, Integer> keptByCrop = new HashMap<>();
        Map<String, Integer> deposited = new LinkedHashMap<>();
        String[][] inventory = {
                {"wheat_seeds", "40"}, {"carrot", "3"}, {"wheat_seeds", "12"},
                {"potato", "20"}, {"carrot", "30"},
        };
        for (String[] slot : inventory) {
            int count = Integer.parseInt(slot[1]);
            int kept = keptByCrop.getOrDefault(slot[0], 0);
            int keep = CarryReserve.toKeep(count, kept, perCrop);
            keptByCrop.put(slot[0], kept + keep);
            deposited.merge(slot[0], count - keep, Integer::sum);
        }
        assertEquals(Map.of("wheat_seeds", 9, "carrot", 9, "potato", 9), keptByCrop);
        assertEquals(43, deposited.get("wheat_seeds"));
        assertEquals(24, deposited.get("carrot"));
        assertEquals(11, deposited.get("potato"));
    }
}
