package com.alex.test.village.villagers.builder.copy;

import com.alex.test.village.villagers.builder.copy.LandTrust.Sample;
import com.alex.test.village.villagers.builder.copy.LandTrust.Thresholds;
import com.alex.test.village.villagers.builder.copy.LandTrust.Vote;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LandTrustTest {

    private static final int BARE_TOP = 64;

    /** One sample per gap: the natural surface that many blocks above the bare land's top. */
    private static List<Sample> gaps(int... gaps) {
        List<Sample> samples = new ArrayList<>();
        for (int i = 0; i < gaps.length; i++) samples.add(new Sample(i, 0, BARE_TOP + gaps[i], BARE_TOP));
        return samples;
    }

    private static int[] repeat(int gap, int times) {
        int[] gaps = new int[times];
        java.util.Arrays.fill(gaps, gap);
        return gaps;
    }

    private static int[] join(int[]... parts) {
        return java.util.Arrays.stream(parts).flatMapToInt(java.util.Arrays::stream).toArray();
    }

    private static Vote vote(List<Sample> samples) {
        return LandTrust.vote(samples, Thresholds.DEFAULT);
    }

    @Test
    void aWorldThisGeneratorMadeIsTrusted() {
        Vote vote = vote(gaps(repeat(0, 20)));
        assertTrue(vote.trusted());
        assertEquals(20, vote.within());
    }

    @Test
    void aGapOfOneStillAgrees() {
        Vote vote = vote(gaps(join(repeat(1, 10), repeat(-1, 10))));
        assertTrue(vote.trusted());
        assertEquals(20, vote.within());
    }

    @Test
    void aFewSpotsAPlayerRaisedStillTrust() {
        Vote vote = vote(gaps(join(repeat(0, 18), repeat(3, 2))));
        assertTrue(vote.trusted());
        assertEquals(2, vote.higher());
    }

    @Test
    void anOldChunkWithHillsWhereTheBareLandIsAirIsNotTrusted() {
        Vote vote = vote(gaps(join(repeat(0, 10), repeat(6, 5), repeat(-7, 5))));
        assertFalse(vote.trusted());
        assertEquals(5, vote.higher());
        assertEquals(5, vote.lower());
    }

    @Test
    void groundDugBelowTheBareLandDoesNotCountAgainst() {
        // Lower ground only sends the judge back to today's rule; it never pulls a hill in.
        Vote vote = vote(gaps(join(repeat(0, 10), repeat(-4, 10))));
        assertTrue(vote.trusted());
        assertEquals(10, vote.lower());
    }

    @Test
    void tooFewUsableSamplesIsNotTrusted() {
        assertFalse(vote(gaps(repeat(0, 7))).trusted());
        assertTrue(vote(gaps(repeat(0, 8))).trusted());
    }

    @Test
    void unusableSamplesAreLookedAtButNotCounted() {
        List<Sample> samples = gaps(repeat(0, 10));
        for (int i = 0; i < 5; i++) samples.add(new Sample(100 + i, 0, LandTrust.NONE, BARE_TOP));
        for (int i = 0; i < 5; i++) samples.add(new Sample(200 + i, 0, BARE_TOP, LandTrust.NONE));
        Vote vote = vote(samples);
        assertEquals(20, vote.looked());
        assertEquals(10, vote.usable());
        assertTrue(vote.trusted());
    }

    @Test
    void gapsAreCountedBySizeEitherWay() {
        assertArrayEquals(new int[] {1, 1, 1, 1, 2}, vote(gaps(0, 1, -2, 3, 9, -9)).byGap());
    }
}
