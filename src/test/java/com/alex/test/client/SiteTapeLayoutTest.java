package com.alex.test.client;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SiteTapeLayoutTest {

    /** Every post on the ring round the site, corners included, none inside, at most maxSpan apart in turn. */
    private static void check(int ox, int oz, int sx, int sz, int maxSpan) {
        int[][] posts = SiteTapeLayout.posts(ox, oz, sx, sz, maxSpan);
        int minX = ox - 1, minZ = oz - 1, maxX = ox + sx, maxZ = oz + sz;
        Set<List<Integer>> seen = new HashSet<>();
        for (int i = 0; i < posts.length; i++) {
            int[] p = posts[i], next = posts[(i + 1) % posts.length];
            assertTrue(seen.add(List.of(p[0], p[1])), "no post twice: " + p[0] + "," + p[1]);
            boolean onRing = (p[0] == minX || p[0] == maxX) && p[1] >= minZ && p[1] <= maxZ
                    || (p[1] == minZ || p[1] == maxZ) && p[0] >= minX && p[0] <= maxX;
            assertTrue(onRing, "post on the ring: " + p[0] + "," + p[1]);
            int dx = Math.abs(next[0] - p[0]), dz = Math.abs(next[1] - p[1]);
            assertTrue(dx == 0 || dz == 0, "the tape runs along a side");
            assertTrue(dx + dz >= 1 && dx + dz <= maxSpan, "posts 1 to " + maxSpan + " apart, got " + (dx + dz));
        }
        for (List<Integer> corner : List.of(List.of(minX, minZ), List.of(maxX, minZ), List.of(maxX, maxZ),
                List.of(minX, maxZ))) {
            assertTrue(seen.contains(corner), "corner post " + corner);
        }
    }

    @Test
    void smallSiteHasItsCornersAndEvenSpans() {
        int[][] posts = SiteTapeLayout.posts(0, 0, 4, 1, 4);
        assertArrayEquals(new int[] {-1, -1}, posts[0], "starts at the north-west corner");
        assertArrayEquals(new int[][] {{-1, -1}, {2, -1}, {4, -1}, {4, 1}, {1, 1}, {-1, 1}}, posts);
        check(0, 0, 4, 1, 4);
    }

    @Test
    void anySizeKeepsTheRules() {
        for (int sx = 1; sx <= 20; sx++) {
            for (int sz = 1; sz <= 20; sz += 3) check(100, -40, sx, sz, 4);
        }
        check(-7, 3, 64, 48, 4);
        check(0, 0, 9, 9, 3);
    }

    @Test
    void oneBlockSiteIsAFourPostRing() {
        int[][] posts = SiteTapeLayout.posts(5, 5, 1, 1, 4);
        assertEquals(4, posts.length);
        assertFalse(List.of(posts).stream().anyMatch(p -> p[0] == 5 && p[1] == 5), "never in the site");
    }
}
