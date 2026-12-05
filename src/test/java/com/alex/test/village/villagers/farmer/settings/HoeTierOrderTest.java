package com.alex.test.village.villagers.farmer.settings;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the Equipment tab's required worst-to-best hoe order. Exercised
 * against {@link HoeTierRank} rather than {@link FarmerSettings.HoeTier}
 * directly, since the latter (and the menu/screen classes) reference
 * Minecraft types that are not on this project's plain-JUnit test
 * classpath — {@link HoeTierRank} is this ordering's deliberately
 * Minecraft-free source of truth, kept name-for-name in sync with
 * {@code FarmerSettings.HoeTier.DISPLAY_ORDER}.
 */
class HoeTierOrderTest {

    @Test
    void declarationOrderIsExplicitWorstToBest() {
        assertArrayEquals(
                new HoeTierRank[] {
                        HoeTierRank.WOODEN, HoeTierRank.GOLDEN, HoeTierRank.STONE,
                        HoeTierRank.IRON, HoeTierRank.DIAMOND, HoeTierRank.NETHERITE
                },
                HoeTierRank.values());
    }

    @Test
    void rankStrictlyIncreasesAlongDeclarationOrder() {
        HoeTierRank[] order = HoeTierRank.values();
        for (int i = 1; i < order.length; i++) {
            assertTrue(order[i - 1].rank() < order[i].rank(),
                    order[i - 1] + " should rank below " + order[i]);
        }
    }

    @Test
    void ranksStartAtOneAndAreContiguous() {
        HoeTierRank[] order = HoeTierRank.values();
        for (int i = 0; i < order.length; i++) {
            assertEquals(i + 1, order[i].rank());
        }
    }
}
