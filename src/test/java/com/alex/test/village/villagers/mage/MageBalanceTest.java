package com.alex.test.village.villagers.mage;

import com.alex.test.animation.VillagerAnimationState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MageBalanceTest {

    @Test
    void spellsOpenAtTheirMilestones() {
        assertFalse(MageBalance.hasFrostNova(24));
        assertTrue(MageBalance.hasFrostNova(25));
        assertFalse(MageBalance.hasBlink(39));
        assertTrue(MageBalance.hasBlink(40));
        assertFalse(MageBalance.hasWard(49));
        assertTrue(MageBalance.hasWard(50));
        assertEquals(0, MageBalance.chainHits(74));
        assertEquals(3, MageBalance.chainHits(75));
        assertEquals(3, MageBalance.chainHits(89));
        assertEquals(5, MageBalance.chainHits(90));
        assertFalse(MageBalance.hasStarfall(99));
        assertTrue(MageBalance.hasStarfall(100));
    }

    @Test
    void skillMakesEveryNumberBetterBetweenMilestones() {
        assertTrue(MageBalance.boltDamage(100) > MageBalance.boltDamage(1));
        assertTrue(MageBalance.maxMana(100) > MageBalance.maxMana(1));
        assertTrue(MageBalance.manaPerTick(100) > MageBalance.manaPerTick(1));
        assertTrue(MageBalance.secondsPerBolt(100) < MageBalance.secondsPerBolt(1));
        assertTrue(MageBalance.novaSlowTicks(100) > MageBalance.novaSlowTicks(25));
        assertEquals(4f, MageBalance.wardHealth(50));
        assertEquals(8f, MageBalance.wardHealth(MageBalance.STRONG_WARD_LEVEL));
    }

    @Test
    void theSkillTrackIsTheGuardsCurve() {
        assertEquals(0f, MageBalance.experienceForLevel(1));
        assertTrue(MageBalance.experienceForLevel(100) > MageBalance.experienceForLevel(99));
    }

    @Test
    void chainSparkLosesSomeForceAtEveryJump() {
        int level = 100;
        float first = MageBalance.chainDamageAt(level, 0);
        assertEquals(MageBalance.chainDamage(level), first, 1e-6);
        assertTrue(MageBalance.chainDamageAt(level, 4) < MageBalance.chainDamageAt(level, 3));
        assertTrue(MageBalance.chainDamageAt(level, 4) > first / 2f);
    }

    @Test
    void starfallDropsOneStarAMobFromThreeToFive() {
        assertEquals(3, MageBalance.starCount(1));
        assertEquals(4, MageBalance.starCount(4));
        assertEquals(5, MageBalance.starCount(12));
    }

    @Test
    void theBoltKeepsItsOwnTiming() {
        for (int level : new int[] {1, 50, 100}) {
            int release = MageCastTiming.releaseTicks(MageCastTiming.Clip.BOLT, level);
            assertEquals(MageBalance.castTicks(level), release);
            assertEquals(MageBalance.castAnimationSpeed(release),
                    MageCastTiming.clipSpeed(MageCastTiming.Clip.BOLT, release), 1e-6);
        }
        // A novice plays the bolt clip at its own pace.
        assertEquals(1f, MageCastTiming.clipSpeed(MageCastTiming.Clip.BOLT,
                MageCastTiming.releaseTicks(MageCastTiming.Clip.BOLT, 1)), 1e-6);
    }

    @Test
    void everyCastLandsItsReleaseFrameOnTheSpell() {
        for (MageCastTiming.Clip clip : MageCastTiming.Clip.values()) {
            // A novice: the clip's own pace, so the release is the clip's frame plus the blend.
            int novice = MageCastTiming.releaseTicks(clip, 1);
            assertEquals(1f, MageCastTiming.clipSpeed(clip, novice), 1e-6, clip + " novice pace");
            // A master casts faster, and the clip speeds up to match.
            int master = MageCastTiming.releaseTicks(clip, 100);
            assertTrue(master < novice, clip + " is quicker for a master");
            assertTrue(MageCastTiming.clipSpeed(clip, master) > 1f);
            // The frame reached at the release, after the blend, is the release frame.
            float clipTicksAtRelease = master * MageCastTiming.clipSpeed(clip, master)
                    - VillagerAnimationState.WORK_BLEND_TICKS;
            assertTrue(clipTicksAtRelease > 0 && clipTicksAtRelease
                    < VillagerAnimationState.cycleTicks(MageCastTiming.state(clip)), clip + " releases inside its clip");
        }
    }

    @Test
    void everyCastIsTheMagesOwnBareHandedClip() {
        for (MageCastTiming.Clip clip : MageCastTiming.Clip.values()) {
            assertTrue(MageCastTiming.state(clip).isMageCast(), clip + " plays a mage clip");
            assertNotNull(MageCastTiming.castingHand(clip));
        }
        assertNull(MageCastTiming.otherHand(MageCastTiming.Clip.BOLT));
        assertNotNull(MageCastTiming.otherHand(MageCastTiming.Clip.STARFALL));
        // Starfall and Ward raise the casting hand over the head; the nova's is low.
        assertTrue(MageCastTiming.castingHand(MageCastTiming.Clip.STARFALL).up() > 1.7);
        assertTrue(MageCastTiming.castingHand(MageCastTiming.Clip.WARD).up() > 1.7);
        assertTrue(MageCastTiming.castingHand(MageCastTiming.Clip.NOVA).up() < 1.0);
    }
}
