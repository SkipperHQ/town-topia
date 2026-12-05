package com.alex.test.village.raid.warlord;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WarlordMathTest {

    @Test
    void healthByLevel() {
        double[] want = {150, 200, 250, 300, 350};
        for (int level = 1; level <= 5; level++) {
            assertEquals(want[level - 1], WarlordMath.maxHealth(level), 1e-9, "level " + level);
        }
        assertEquals(150, WarlordMath.maxHealth(0), 1e-9);
        assertEquals(350, WarlordMath.maxHealth(9), 1e-9);
    }

    @Test
    void damageByLevel() {
        assertEquals(12, WarlordMath.swingDamage(1), 1e-9);
        assertEquals(13.5, WarlordMath.swingDamage(2), 1e-9);
        assertEquals(18, WarlordMath.swingDamage(5), 1e-9);
        assertEquals(8, WarlordMath.slamDamage(1), 1e-9);
        assertEquals(12, WarlordMath.slamDamage(5), 1e-9);
        assertEquals(6, WarlordMath.chargeDamage(1), 1e-9);
        assertEquals(10, WarlordMath.chargeDamage(5), 1e-9);
    }

    @Test
    void enragedAtHalfHealth() {
        assertFalse(WarlordMath.enraged(76, 150));
        assertTrue(WarlordMath.enraged(75, 150));
    }

    @Test
    void angryIsFaster() {
        assertEquals(40, WarlordMath.swingIntervalTicks(false));
        assertEquals(30, WarlordMath.swingIntervalTicks(true));
        assertEquals(200, WarlordMath.slamCooldownTicks(false));
        assertEquals(120, WarlordMath.slamCooldownTicks(true));
        assertEquals(0.25, WarlordMath.walkSpeed(false), 1e-9);
        assertEquals(0.2875, WarlordMath.walkSpeed(true), 1e-9);
    }

    @Test
    void slamNeedsACrowdAndTheCooldown() {
        assertFalse(WarlordMath.wantsSlam(2, 1000, false));
        assertTrue(WarlordMath.wantsSlam(3, 200, false));
        assertFalse(WarlordMath.wantsSlam(3, 199, false));
        assertTrue(WarlordMath.wantsSlam(3, 120, true));
    }

    @Test
    void chargeRunsTwoAndAHalfTimesItsRealWalkingPace() {
        // A ground mob's walking pace is about 0.55 blocks a tick per point of movement speed.
        assertEquals(2.5 * 0.55 * 0.25, WarlordMath.chargeBlocksPerTick(0.25), 1e-9);
        assertEquals(2.5 * 0.55 * 0.2875, WarlordMath.chargeBlocksPerTick(WarlordMath.walkSpeed(true)), 1e-9);
        assertTrue(WarlordMath.chargeBlocksPerTick(0.25) < 0.4, "not the 0.625 a tick it ran at before");
    }

    @Test
    void chargeStopsAFewBlocksPastWhereItsTargetStood() {
        assertEquals(11.0, WarlordMath.chargeRunLength(8.0), 1e-9);
        assertEquals(19.0, WarlordMath.chargeRunLength(16.0), 1e-9);
    }

    @Test
    void clipMomentsCountTheBlendBeforeTheClip() {
        // A triggered clip starts after a 2-tick blend, and plays
        // 1.15 times as fast when enraged.
        assertEquals(14, WarlordMath.clipTicks(WarlordMath.SWING_WINDUP_TICKS, false));
        assertEquals(12, WarlordMath.clipTicks(WarlordMath.SWING_WINDUP_TICKS, true));
        assertEquals(22, WarlordMath.clipTicks(WarlordMath.SLAM_WINDUP_TICKS, false));
        assertEquals(19, WarlordMath.clipTicks(WarlordMath.SLAM_WINDUP_TICKS, true));
    }

    @Test
    void clipSecondsAfterATrigger() {
        assertEquals(0.0, WarlordMath.clipSeconds(0, false), 1e-9);
        assertEquals(0.0, WarlordMath.clipSeconds(2, false), 1e-9);
        assertEquals(1.0, WarlordMath.clipSeconds(22, false), 1e-9);
        assertEquals((12 * 1.15 - 2) / 20, WarlordMath.clipSeconds(12, true), 1e-9);
    }

    @Test
    void theChargeSetsOffAsTheRoarEnds() {
        // The roar clip is 1.6 s: the run starts once it has played out, not mid-roar.
        assertEquals(34, WarlordMath.clipTicks(WarlordMath.CHARGE_WINDUP_TICKS, false));
        assertEquals(30, WarlordMath.clipTicks(WarlordMath.CHARGE_WINDUP_TICKS, true));
    }

    @Test
    void swingHitsWhatStandsUnderTheFallingBlade() {
        double player = 0.3;
        assertTrue(WarlordMath.inSwingZone(2.75, 0.0, player), "where the blade lands");
        assertTrue(WarlordMath.inSwingZone(1.0, 0.5, player), "close in front, under the arc");
        assertTrue(WarlordMath.inSwingZone(3.85, 0.0, player), "the blade tip just reaches its near side");
        assertFalse(WarlordMath.inSwingZone(4.0, 0.0, player), "past the tip");
        assertTrue(WarlordMath.inSwingZone(2.5, 0.9, player), "a shoulder under the blade");
        assertFalse(WarlordMath.inSwingZone(2.5, 1.2, player), "beside the blade");
        assertFalse(WarlordMath.inSwingZone(-1.0, 0.0, player), "behind it");
        // A wide iron golem (1.4) is reached a little farther out than a player.
        assertTrue(WarlordMath.inSwingZone(4.2, 0.0, 0.7));
    }

    @Test
    void aSwingStartsOnlyWhereItsBladeReaches() {
        // Its attack box reaches SWING_START_REACH past its own half width (0.7):
        // a target standing still at that edge is under the blade, with room to step back.
        double startsAt = 0.7 + WarlordMath.SWING_START_REACH;
        assertTrue(WarlordMath.inSwingZone(startsAt + 0.3, 0.0, 0.3));
        assertTrue(WarlordMath.SWING_REACH - startsAt >= 0.8, "time to dodge");
    }

    @Test
    void spinDamageIsThreeQuartersOfTheSwing() {
        assertEquals(9.0, WarlordMath.spinDamage(1), 1e-9);
        assertEquals(13.5, WarlordMath.spinDamage(5), 1e-9);
    }

    @Test
    void spinNeedsTwoFoesAroundAndTheCooldown() {
        assertFalse(WarlordMath.wantsSpin(1, 1000, false));
        assertTrue(WarlordMath.wantsSpin(2, 160, false));
        assertFalse(WarlordMath.wantsSpin(2, 159, false));
        assertTrue(WarlordMath.wantsSpin(2, 100, true));
    }

    @Test
    void spinBladeTurnsOnceAroundFromItsRightSide() {
        // The clip holds the blade out to its right (69 degrees) until 0.45 s, then turns
        // it once around through its front and left, done by 1.05 s.
        assertEquals(69.0, WarlordMath.spinBladeBearing(0.0), 1e-9);
        assertEquals(69.0, WarlordMath.spinBladeBearing(0.45), 1e-9);
        assertEquals(69.0 - 180.0, WarlordMath.spinBladeBearing(0.75), 1e-9);
        assertEquals(69.0 - 360.0, WarlordMath.spinBladeBearing(1.05), 1e-9);
        assertEquals(69.0 - 360.0, WarlordMath.spinBladeBearing(1.6), 1e-9);
        assertTrue(WarlordMath.spinBladeBearing(0.6) < WarlordMath.spinBladeBearing(0.5));
    }

    @Test
    void spinBladeSweepsPastABearingOnce() {
        assertTrue(WarlordMath.sweptPast(69, 40, 50));
        assertFalse(WarlordMath.sweptPast(69, 40, 30));
        assertFalse(WarlordMath.sweptPast(69, 40, 80));
        // -225 is the same bearing as 135 (behind it, to its right), reached on the way round.
        assertTrue(WarlordMath.sweptPast(-200, -250, 135));
        assertFalse(WarlordMath.sweptPast(-200, -250, 170));
        assertFalse(WarlordMath.sweptPast(50, 50, 50), "no sweep, no hit");
    }

    @Test
    void spinReachesTheFoesAroundIt() {
        assertTrue(WarlordMath.inSpinZone(3.3, 0.3));
        assertTrue(WarlordMath.inSpinZone(1.0, 0.3));
        assertFalse(WarlordMath.inSpinZone(4.5, 0.3));
    }

    @Test
    void chargeRange() {
        assertFalse(WarlordMath.inChargeRange(7.9));
        assertTrue(WarlordMath.inChargeRange(8));
        assertTrue(WarlordMath.inChargeRange(16));
        assertFalse(WarlordMath.inChargeRange(16.1));
    }
}
