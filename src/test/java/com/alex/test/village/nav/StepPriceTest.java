package com.alex.test.village.nav;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StepPriceTest {

    @AfterEach
    void defaults() {
        StepPrice.climbExtra = StepPrice.CLIMB_EXTRA_DEFAULT;
        StepPrice.dropExtraPerBlock = StepPrice.DROP_EXTRA_DEFAULT;
    }

    @Test
    void levelAndHalfStepsCostOneTile() {
        assertEquals(10, StepPrice.ground(0.0, false, false));
        assertEquals(10, StepPrice.ground(0.5, false, false));   // onto a slab
        assertEquals(10, StepPrice.ground(-0.5, false, false));  // off a slab
        assertEquals(10, StepPrice.ground(0.0625, false, false)); // a carpet
    }

    @Test
    void stairFrontIsWalkedBothWays() {
        assertEquals(10, StepPrice.ground(1.0, true, false));
        assertEquals(10, StepPrice.ground(-1.0, false, true));
    }

    @Test
    void fullBlockAndStairSideAreClimbs() {
        assertEquals(25, StepPrice.ground(1.0, false, false));
        assertEquals(25, StepPrice.ground(1.125, true, false)); // too high for two half steps
    }

    @Test
    void dropsCostPerBlock() {
        assertEquals(25, StepPrice.ground(-1.0, false, false));
        assertEquals(40, StepPrice.ground(-2.0, false, false));
        assertEquals(55, StepPrice.ground(-3.0, false, false));
        assertEquals(40, StepPrice.ground(-2.0, false, true)); // a stair's low half is no help two blocks up
    }

    @Test
    void stairsWinWithinOneAndAHalfTilesPerBlock() {
        // Three blocks up: straight over the blocks, or stairs 1, 2, 3 tiles to the side.
        int blocks = 3 * StepPrice.ground(1.0, false, false);
        for (int aside = 1; aside <= 3; aside++) {
            int stairs = 2 * aside * StepPrice.FLAT + 3 * StepPrice.ground(1.0, true, false);
            assertEquals(aside <= 2, stairs < blocks, "stairs " + aside + " aside");
        }
    }

    @Test
    void callNamesWhatTheBodyDoes() {
        assertEquals(StepPrice.Call.LEVEL, StepPrice.call(0.5, false, false));
        assertEquals(StepPrice.Call.WALK_UP, StepPrice.call(1.0, true, false));
        assertEquals(StepPrice.Call.CLIMB, StepPrice.call(1.0, false, true));
        assertEquals(StepPrice.Call.WALK_DOWN, StepPrice.call(-1.0, false, true));
        assertEquals(StepPrice.Call.DROP, StepPrice.call(-1.0, true, false));
    }

    @Test
    void liveTuningChangesThePrice() {
        StepPrice.climbExtra = 5;
        StepPrice.dropExtraPerBlock = 0;
        assertEquals(15, StepPrice.ground(1.0, false, false));
        assertEquals(10, StepPrice.ground(-2.0, false, false));
        assertTrue(StepPrice.ground(1.0, true, false) <= StepPrice.ground(1.0, false, false));
    }
}
