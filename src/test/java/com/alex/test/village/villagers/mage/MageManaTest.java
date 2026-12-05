package com.alex.test.village.villagers.mage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MageManaTest {

    @Test
    void aNewMageStartsFullAndNeverOverfills() {
        MageMana mana = MageMana.full(1, 0L);
        assertEquals(MageBalance.maxMana(1), mana.current(0L, 1));
        assertEquals(MageBalance.maxMana(1), mana.current(100_000L, 1));
    }

    @Test
    void spendingTakesTheCostAndManaComesBackOverTime() {
        MageMana mana = MageMana.full(1, 0L);
        assertTrue(mana.trySpend(MageBalance.NOVA_MANA, 0L, 1));
        float after = mana.current(0L, 1);
        assertEquals(MageBalance.maxMana(1) - MageBalance.NOVA_MANA, after, 1e-4);
        // Two mana a second at level 1: ten seconds gives twenty back.
        assertEquals(after + 20f, mana.current(200L, 1), 1e-3);
    }

    @Test
    void aSpellTooDearIsNotCastAndCostsNothing() {
        MageMana mana = new MageMana(10f, 0L);
        assertFalse(mana.trySpend(MageBalance.WARD_MANA, 0L, 50));
        assertEquals(10f, mana.current(0L, 50), 1e-6);
    }

    @Test
    void aClockThatWentBackwardsGivesNothingBack() {
        MageMana mana = new MageMana(10f, 1000L);
        assertEquals(10f, mana.current(10L, 1), 1e-6);
    }
}
