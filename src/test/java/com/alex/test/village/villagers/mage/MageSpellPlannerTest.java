package com.alex.test.village.villagers.mage;

import com.alex.test.village.villagers.mage.MageSpellPlanner.Situation;
import com.alex.test.village.villagers.mage.MageSpellPlanner.Spell;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MageSpellPlannerTest {

    private static Situation fight(int level, float mana, int reagents, int pack, int chain,
                                   boolean ward, boolean starfallUsed) {
        return new Situation(level, mana, reagents, pack, chain, ward, starfallUsed,
                true, true, true, Set.of());
    }

    @Test
    void aNoviceOnlyHasTheBolt() {
        assertEquals(Spell.ARCANE_BOLT, MageSpellPlanner.choose(fight(1, 100, 64, 6, 6, true, false)));
    }

    @Test
    void aPackIsFrozenOnceTheNovaIsLearnt() {
        assertEquals(Spell.FROST_NOVA, MageSpellPlanner.choose(fight(25, 100, 5, 2, 1, false, false)));
        assertEquals(Spell.ARCANE_BOLT, MageSpellPlanner.choose(fight(25, 100, 5, 1, 1, false, false)));
    }

    @Test
    void withoutReagentsTheMageStillFightsWithBoltsAndWards() {
        assertEquals(Spell.ARCANE_BOLT, MageSpellPlanner.choose(fight(100, 150, 0, 6, 6, false, false)));
        assertEquals(Spell.WARD, MageSpellPlanner.choose(fight(100, 150, 0, 6, 6, true, false)));
    }

    @Test
    void aGuardAboutToFallIsWardedFirst() {
        assertEquals(Spell.WARD, MageSpellPlanner.choose(fight(100, 150, 10, 6, 6, true, false)));
        // Not enough mana for the ward: the fight goes on.
        assertEquals(Spell.ARCANE_BOLT, MageSpellPlanner.choose(fight(100, 10, 10, 6, 6, true, false)));
    }

    @Test
    void starfallFallsOncePerFightOnABigPack() {
        assertEquals(Spell.STARFALL, MageSpellPlanner.choose(fight(100, 150, 10, 3, 3, false, false)));
        assertEquals(Spell.FROST_NOVA, MageSpellPlanner.choose(fight(100, 150, 10, 3, 3, false, true)));
        // Two reagents needed: with one, the nova.
        assertEquals(Spell.FROST_NOVA, MageSpellPlanner.choose(fight(100, 150, 1, 3, 3, false, false)));
    }

    @Test
    void theSparkJumpsWhenThereIsSomewhereToJump() {
        assertEquals(Spell.CHAIN_SPARK, MageSpellPlanner.choose(fight(75, 150, 10, 1, 2, false, false)));
        assertEquals(Spell.ARCANE_BOLT, MageSpellPlanner.choose(fight(74, 150, 10, 1, 2, false, false)));
    }

    @Test
    void spellsOnCooldownAreSkipped() {
        Situation s = new Situation(100, 150, 10, 3, 3, true, true, false, false, false, Set.of());
        assertEquals(Spell.ARCANE_BOLT, MageSpellPlanner.choose(s));
    }

    @Test
    void aSpellSwitchedOffInTheSettingsIsNeverCast() {
        Situation s = new Situation(100, 150, 10, 4, 4, true, false, true, true, true,
                Set.of(Spell.WARD, Spell.STARFALL, Spell.FROST_NOVA));
        assertEquals(Spell.CHAIN_SPARK, MageSpellPlanner.choose(s));
        Situation all = new Situation(100, 150, 10, 4, 4, true, false, true, true, true,
                Set.of(Spell.WARD, Spell.STARFALL, Spell.FROST_NOVA, Spell.CHAIN_SPARK));
        assertEquals(Spell.ARCANE_BOLT, MageSpellPlanner.choose(all));
    }
}
