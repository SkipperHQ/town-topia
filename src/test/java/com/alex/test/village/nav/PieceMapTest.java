package com.alex.test.village.nav;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PieceMapTest {

    @Test
    void chainReachesForwardOnly() {
        PieceMap.Builder b = new PieceMap.Builder(3);
        b.link(0, 1, EdgeKind.ORDINARY);
        b.link(1, 2, EdgeKind.ORDINARY);
        PieceMap map = b.build(0, 0);
        assertTrue(map.reaches(0, 2));
        assertFalse(map.reaches(2, 0));
        assertNotEquals(map.componentOf(0), map.componentOf(2));
        // Every ordinary link runs from a higher component id to a lower one; reaches() leans on that.
        assertTrue(map.componentOf(0) > map.componentOf(1));
        assertTrue(map.componentOf(1) > map.componentOf(2));
        assertEquals(3, map.componentCount());
        assertEquals(3, map.pieceCount());
    }

    @Test
    void cycleIsOneComponent() {
        PieceMap.Builder b = new PieceMap.Builder(2);
        b.link(0, 1, EdgeKind.ORDINARY);
        b.link(1, 0, EdgeKind.ORDINARY);
        PieceMap map = b.build(0, 0);
        assertEquals(map.componentOf(0), map.componentOf(1));
        assertEquals(1, map.componentCount());
        assertTrue(map.reaches(1, 0));
    }

    @Test
    void enterOffLinkIsOnlyForIslands() {
        PieceMap.Builder b = new PieceMap.Builder(2);
        b.link(0, 1, EdgeKind.ENTER_OFF);
        PieceMap map = b.build(0, 0);
        assertFalse(map.reaches(0, 1));
        assertFalse(map.accessible(1));
        assertFalse(map.isIsland(1));
    }

    @Test
    void failedLinkKeepsAccessButNotReach() {
        PieceMap.Builder b = new PieceMap.Builder(2);
        b.link(0, 1, EdgeKind.FAILED);
        PieceMap map = b.build(0, 0);
        assertFalse(map.reaches(0, 1));
        assertTrue(map.accessible(1));
        assertFalse(map.isIsland(1));
    }

    @Test
    void unreachedPieceIsIsland() {
        PieceMap.Builder b = new PieceMap.Builder(3);
        b.link(0, 1, EdgeKind.ORDINARY);
        PieceMap map = b.build(0, 0);
        assertArrayEquals(new int[] {2}, map.islands());
        assertTrue(map.isIsland(2));
        assertFalse(map.isIsland(0));
        assertFalse(map.isIsland(1));
    }

    @Test
    void oneWayDropLandingIsKeptButNotRoutable() {
        // Shore 0 is floor, landing 1 is deep water: the drop in is the only edge, nothing leads back.
        PieceMap.Builder b = new PieceMap.Builder(2);
        b.link(0, 1, EdgeKind.ENTER_OFF);
        PieceMap map = b.build(0, 0);
        assertFalse(map.isIsland(1));
        assertFalse(map.accessible(1));
        assertFalse(map.reaches(0, 1));
        assertTrue(map.accessible(0));
        assertEquals(0, map.islands().length);
    }

    @Test
    void noRootsMeansNoIslandsAndNothingAccessible() {
        PieceMap.Builder b = new PieceMap.Builder(2);
        b.link(0, 1, EdgeKind.ORDINARY);
        PieceMap map = b.build(-1, -1);
        assertFalse(map.isIsland(0));
        assertFalse(map.accessible(0));
        assertEquals(0, map.islands().length);
        assertTrue(map.reaches(0, 1));
    }
}
