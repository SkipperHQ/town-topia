package com.alex.test.village.villagers.druid.behavior;

import com.alex.test.village.villagers.druid.behavior.DruidTune.Note;
import com.alex.test.village.villagers.druid.behavior.DruidTune.Phrase;
import com.alex.test.village.villagers.druid.behavior.DruidTune.Singer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The druid's hummed tune: note-block pitches, short phrases, and rests between them. */
class DruidTuneTest {

    /** A note as it was started: the tick, which phrase and which note of it. */
    private record Heard(int tick, int phrase, Note note) {}

    @Test
    void pitchIsNoteBlockStyle() {
        assertEquals(0.5f, DruidTune.pitch(0), 1e-6f);
        assertEquals(1.0f, DruidTune.pitch(12), 1e-6f);
        assertEquals(2.0f, DruidTune.pitch(24), 1e-6f);
        assertEquals(0.8909f, DruidTune.pitch(DruidTune.DO), 1e-4f);
        assertEquals(1.3348f, DruidTune.pitch(DruidTune.SO), 1e-4f);
    }

    @Test
    void phrasesAreShortCalmAndInTune() {
        Set<Integer> scale = Set.of(DruidTune.LOW_SO, DruidTune.LOW_LA, DruidTune.DO, DruidTune.RE,
                DruidTune.MI, DruidTune.SO, DruidTune.LA);
        Set<String> names = new HashSet<>();
        assertTrue(DruidTune.PHRASES.size() >= 4, "a few phrases to pick from");
        for (Phrase phrase : DruidTune.PHRASES) {
            assertTrue(names.add(phrase.name()), "names differ: " + phrase.name());
            int notes = phrase.notes().size();
            assertTrue(notes >= 4 && notes <= 8, phrase.name() + " has " + notes + " notes");
            assertTrue(phrase.ticks() <= 100, phrase.name() + " is over 5 s");
            for (Note note : phrase.notes()) {
                assertTrue(scale.contains(note.key()), phrase.name() + ": " + note.key() + " is off the scale");
                // A villager voice far from its own pitch sounds like a chipmunk or a growl.
                assertTrue(note.pitch() >= 0.65f && note.pitch() <= 1.5f, phrase.name() + ": pitch " + note.pitch());
                assertTrue(note.ticks() >= DruidTune.EIGHTH_TICKS, "no note under an eighth");
            }
            // Every phrase comes to rest on a long note.
            Note last = phrase.notes().get(notes - 1);
            assertTrue(last.eighths() >= 4, phrase.name() + " ends on a short note");
        }
    }

    @Test
    void phrasesKeepTheirRhythmAndRestBetween() {
        Singer singer = new Singer(42L);
        List<Heard> heard = hum(singer, 24_000, null);
        List<List<Heard>> phrases = splitIntoPhrases(heard);
        assertTrue(phrases.size() > 100, "20 minutes of work should hold many phrases: " + phrases.size());

        int first = heard.get(0).tick();
        assertTrue(first >= DruidTune.FIRST_MIN_TICKS && first <= DruidTune.FIRST_MAX_TICKS,
                "first phrase 1-2 s in, was tick " + first);

        Set<Integer> used = new HashSet<>();
        int sung = 0;
        for (int i = 0; i < phrases.size(); i++) {
            List<Heard> notes = phrases.get(i);
            Phrase phrase = DruidTune.PHRASES.get(notes.get(0).phrase());
            used.add(notes.get(0).phrase());
            assertEquals(phrase.notes().size(), notes.size(), "a whole phrase, never restarted part-way");
            int at = notes.get(0).tick();
            for (int n = 0; n < notes.size(); n++) {
                assertSame(phrase.notes().get(n), notes.get(n).note());
                assertEquals(at, notes.get(n).tick(), "note " + n + " of " + phrase.name() + " on its beat");
                at += phrase.notes().get(n).ticks();
            }
            sung += phrase.ticks();
            if (i + 1 < phrases.size()) {
                List<Heard> next = phrases.get(i + 1);
                int rest = next.get(0).tick() - at;
                assertTrue(rest >= DruidTune.REST_MIN_TICKS && rest <= DruidTune.REST_MAX_TICKS,
                        "rest of " + rest + " ticks after " + phrase.name());
                assertNotEquals(notes.get(0).phrase(), next.get(0).phrase(), "the same phrase twice running");
            }
        }
        assertEquals(DruidTune.PHRASES.size(), used.size(), "every phrase comes up");
        double share = sung / 24_000.0;
        assertTrue(share > 0.25 && share < 0.6, "humming, not constant: sings " + share + " of the time");
    }

    @Test
    void aOneTickGapHoldsThePhraseBackWithoutRestartingIt() {
        Singer steady = new Singer(7L);
        Singer blipped = new Singer(7L);
        List<Heard> plain = hum(steady, 400, null);
        int firstNote = plain.get(0).tick();
        // Quiet for one tick just after the phrase's first note.
        List<Heard> withGap = hum(blipped, 400, tick -> tick != firstNote + 2);
        assertEquals(plain.get(0), withGap.get(0));
        Heard second = plain.get(1);
        assertEquals(new Heard(second.tick() + 1, second.phrase(), second.note()), withGap.get(1),
                "the second note of the same phrase, one tick late");
    }

    @Test
    void aLongerStopEndsThePhraseAndRests() {
        Singer singer = new Singer(3L);
        Note note = null;
        int tick = 0;
        while (note == null) {
            note = singer.tick(true, true);
            tick++;
        }
        assertTrue(singer.singing());
        for (int i = 0; i < 10; i++) assertNull(singer.tick(false, true));
        assertFalse(singer.singing(), "the job ended mid-phrase: the phrase is dropped");
        for (int i = 0; i < DruidTune.REST_MIN_TICKS - 1; i++) {
            assertNull(singer.tick(true, true), "a rest before the next phrase, tick " + i);
        }
    }

    @Test
    void twoDruidsTakeTurnsInsteadOfSingingOverEachOther() {
        Singer a = new Singer(1L);
        Singer b = new Singer(2L);
        int phrasesA = 0;
        int phrasesB = 0;
        int lastPhraseA = -1;
        int lastPhraseB = -1;
        int notesLeftA = 0;
        int notesLeftB = 0;
        for (int tick = 1; tick <= 24_000; tick++) {
            // In the order the client ticks them: each one asks about the other.
            Note noteA = a.tick(true, !b.singing());
            Note noteB = b.tick(true, !a.singing());
            assertFalse(a.singing() && b.singing(), "both mid-phrase at tick " + tick);
            if (noteA != null && notesLeftA-- <= 0) {
                phrasesA++;
                notesLeftA = DruidTune.PHRASES.get(a.phraseIndex()).notes().size() - 1;
                lastPhraseA = tick;
            }
            if (noteB != null && notesLeftB-- <= 0) {
                phrasesB++;
                notesLeftB = DruidTune.PHRASES.get(b.phraseIndex()).notes().size() - 1;
                lastPhraseB = tick;
            }
        }
        assertTrue(phrasesA > 60 && phrasesB > 60, "both get their turns: " + phrasesA + " and " + phrasesB);
        assertTrue(lastPhraseA > 0 && lastPhraseB > 0);
    }

    @Test
    void druidsKeepTheirOwnTiming() {
        List<Heard> one = hum(new Singer(11L), 2_000, null);
        List<Heard> other = hum(new Singer(12L), 2_000, null);
        assertNotEquals(one.stream().map(Heard::tick).toList(), other.stream().map(Heard::tick).toList());
    }

    @Test
    void notesOfOnePhraseShareOneRecording() {
        Singer singer = new Singer(5L);
        List<Long> seeds = new ArrayList<>();
        int left = 0;
        for (int tick = 1; tick <= 2_000; tick++) {
            Note note = singer.tick(true, true);
            if (note == null) continue;
            if (left-- <= 0) {
                left = DruidTune.PHRASES.get(singer.phraseIndex()).notes().size() - 1;
                seeds.add(singer.voiceSeed());
            } else {
                assertEquals(seeds.get(seeds.size() - 1), singer.voiceSeed());
            }
        }
        assertTrue(seeds.size() >= 2);
        assertNotEquals(seeds.get(0), seeds.get(1), "the next phrase may pick another recording");
    }

    /** Ticks {@code singer} for {@code ticks} ticks, humming when {@code humming} says so (always when null). */
    private static List<Heard> hum(Singer singer, int ticks, java.util.function.IntPredicate humming) {
        List<Heard> heard = new ArrayList<>();
        for (int tick = 1; tick <= ticks; tick++) {
            Note note = singer.tick(humming == null || humming.test(tick), true);
            if (note != null) heard.add(new Heard(tick, singer.phraseIndex(), note));
        }
        return heard;
    }

    /** Notes grouped by phrase: a phrase is as many notes as it has, from where the last one ended. */
    private static List<List<Heard>> splitIntoPhrases(List<Heard> heard) {
        List<List<Heard>> phrases = new ArrayList<>();
        int i = 0;
        while (i < heard.size()) {
            int size = DruidTune.PHRASES.get(heard.get(i).phrase()).notes().size();
            if (i + size > heard.size()) break;
            phrases.add(heard.subList(i, i + size));
            i += size;
        }
        return phrases;
    }
}
