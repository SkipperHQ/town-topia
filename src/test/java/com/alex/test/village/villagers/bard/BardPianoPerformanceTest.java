package com.alex.test.village.villagers.bard;

import com.alex.test.village.villagers.bard.behavior.BardPianoPerformance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BardPianoPerformanceTest {
    @Test
    void playsTheEntireRecordingBeforeFinishing() {
        BardPianoPerformance piano = new BardPianoPerformance();
        assertFalse(piano.finished(9000));
        piano.start(10000);
        assertFalse(piano.finished(12640));
        assertTrue(piano.finished(12641));
        assertTrue(piano.finished(14000));
    }

    @Test
    void repeatedStartDoesNotExtendOrRestartTheSong() {
        BardPianoPerformance piano = new BardPianoPerformance();
        piano.start(1000);
        piano.start(3000);
        assertTrue(piano.finished(3641));
    }
}
