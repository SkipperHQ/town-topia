package com.alex.test.village.villagers.mage;

import com.alex.test.village.villagers.mage.MageTargeting.Point;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MageTargetingTest {

    @Test
    void theNovaGoesWhereTheMobsArePackedTogether() {
        List<Point> mobs = List.of(
                new Point(0, 64, 0),          // a lone zombie
                new Point(20, 64, 20),
                new Point(21, 64, 20),
                new Point(20, 64, 22),        // a pack of three
                new Point(40, 64, 0));
        MageTargeting.Cluster cluster = MageTargeting.densest(mobs, MageBalance.NOVA_RADIUS);
        assertEquals(3, cluster.count());
        assertTrue(cluster.index() >= 1 && cluster.index() <= 3);
    }

    @Test
    void aMobOnARoofIsNotInTheNovaBelowIt() {
        List<Point> mobs = List.of(new Point(0, 64, 0), new Point(1, 64, 0), new Point(0, 70, 1));
        assertEquals(2, MageTargeting.densest(mobs, MageBalance.NOVA_RADIUS).count());
    }

    @Test
    void noMobsNoCluster() {
        assertEquals(MageTargeting.Cluster.NONE, MageTargeting.densest(List.of(), 4.0));
    }

    @Test
    void theSparkJumpsToTheNearestMobItHasNotHitYet() {
        List<Point> mobs = List.of(
                new Point(0, 64, 0),
                new Point(4, 64, 0),
                new Point(2, 64, 0),
                new Point(30, 64, 0));        // out of reach of everyone
        List<Integer> path = MageTargeting.chain(mobs, 0, MageBalance.CHAIN_JUMP_RANGE, 5);
        assertEquals(List.of(0, 2, 1), path);
    }

    @Test
    void theSparkStopsAfterItsJumps() {
        List<Point> mobs = List.of(
                new Point(0, 64, 0), new Point(2, 64, 0), new Point(4, 64, 0),
                new Point(6, 64, 0), new Point(8, 64, 0), new Point(10, 64, 0));
        assertEquals(3, MageTargeting.chainLength(mobs, 0, MageBalance.CHAIN_JUMP_RANGE, 3));
        assertEquals(5, MageTargeting.chainLength(mobs, 0, MageBalance.CHAIN_JUMP_RANGE, 5));
        assertEquals(0, MageTargeting.chainLength(mobs, -1, MageBalance.CHAIN_JUMP_RANGE, 5));
    }
}
