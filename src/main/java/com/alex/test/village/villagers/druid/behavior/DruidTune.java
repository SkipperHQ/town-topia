package com.alex.test.village.villagers.druid.behavior;

import java.util.List;
import java.util.Random;

/**
 * The little tune a druid hums while it grows things: short phrases of
 * villager voices ("hmm", "huh") played as notes, note-block style, with
 * rests between them. Plain Java, so it is tested without the game; the
 * client turns each {@link Note} into a sound ({@code client/DruidCastSound}).
 *
 * <p>The phrases are in a major pentatonic a little under the villager
 * voice's own pitch (the druid is an older voice), so any note sits well
 * after any other and no phrase can sound wrong. One phrase keeps one voice
 * recording throughout ({@link Singer#voiceSeed()}), so its notes differ in
 * pitch only, and the melody is heard rather than a jumble of mumbles.
 */
public final class DruidTune {

    /** The vanilla villager sound each note is sung with. */
    public enum Voice {
        /** The idle mumble, {@code VILLAGER_AMBIENT}. */
        HMM,
        /** The trading "huh", {@code VILLAGER_TRADE}: short, for quick notes. */
        HUH,
        /** The pleased "hm-hm", {@code VILLAGER_YES}: a happy last note. */
        YES
    }

    /** Ticks in one eighth note: 0.3 s, a calm 100 beats a minute. */
    public static final int EIGHTH_TICKS = 6;

    /** Note numbers as on a note block (12 = the voice's own pitch), in the tune's scale. */
    static final int LOW_SO = 5;
    static final int LOW_LA = 7;
    static final int DO = 10;
    static final int RE = 12;
    static final int MI = 14;
    static final int SO = 17;
    static final int LA = 19;

    /**
     * One note: its pitch as a note-block number, how long until the next
     * note (in eighths), and the voice that sings it. A recording longer than
     * the note is faded out as the next one starts.
     */
    public record Note(int key, int eighths, Voice voice) {
        public float pitch() {
            return DruidTune.pitch(key);
        }

        public int ticks() {
            return eighths * EIGHTH_TICKS;
        }
    }

    public record Phrase(String name, List<Note> notes) {
        /** From the first note's start to the end of the last. */
        public int ticks() {
            int ticks = 0;
            for (Note note : notes) ticks += note.ticks();
            return ticks;
        }

        /** The same phrase with its last note in {@code voice}. */
        Phrase endingOn(Voice voice) {
            Note[] copy = notes.toArray(new Note[0]);
            Note last = copy[copy.length - 1];
            copy[copy.length - 1] = new Note(last.key(), last.eighths(), voice);
            return new Phrase(name, List.of(copy));
        }
    }

    /** The phrases a druid picks from, never the same one twice running. */
    public static final List<Phrase> PHRASES = List.of(
            phrase("rise", Voice.HMM,
                    DO, 2, RE, 2, MI, 2, SO, 2, MI, 4),
            phrase("settle", Voice.HMM,
                    SO, 2, MI, 2, RE, 2, DO, 4).endingOn(Voice.YES),
            phrase("lilt", Voice.HUH,
                    MI, 1, MI, 1, RE, 2, DO, 2, RE, 1, MI, 1, DO, 4),
            phrase("lullaby", Voice.HMM,
                    MI, 3, RE, 1, DO, 2, LOW_LA, 2, DO, 4),
            phrase("wander", Voice.HMM,
                    DO, 2, RE, 2, MI, 2, RE, 2, DO, 2, LOW_LA, 2, LOW_SO, 4),
            phrase("skip", Voice.HMM,
                    SO, 1, LA, 1, SO, 2, MI, 2, RE, 1, MI, 1, DO, 4).endingOn(Voice.YES));

    /** Shortest and longest rest between two phrases: 3.5 to 9 s. */
    public static final int REST_MIN_TICKS = 70;
    public static final int REST_MAX_TICKS = 180;
    /** A druid's first phrase starts 1 to 2 s into its dance, once the magic has swelled. */
    public static final int FIRST_MIN_TICKS = 20;
    public static final int FIRST_MAX_TICKS = 40;
    /**
     * While another druid nearby is mid-phrase, one that is due waits and
     * looks again this often, so it answers soon after the other ends
     * instead of singing over it.
     */
    public static final int ANSWER_TICKS = 8;
    /**
     * Not humming for longer than this ends the phrase (the job ended or the
     * druid stopped). Shorter gaps, such as the one tick between two crop
     * steps, only hold the phrase back by that long.
     */
    public static final int BLIP_TICKS = 3;

    private DruidTune() {}

    /** A note block's pitch: 2^((key - 12) / 12), so 0, 12 and 24 are 0.5, 1 and 2. */
    public static float pitch(int key) {
        return (float) Math.pow(2.0, (key - 12) / 12.0);
    }

    /** Pairs of (note number, eighths), all in one voice. */
    private static Phrase phrase(String name, Voice voice, int... keysAndEighths) {
        Note[] notes = new Note[keysAndEighths.length / 2];
        for (int i = 0; i < notes.length; i++) {
            notes[i] = new Note(keysAndEighths[2 * i], keysAndEighths[2 * i + 1], voice);
        }
        return new Phrase(name, List.of(notes));
    }

    /**
     * One druid's place in its tune: which phrase, which note, and how long
     * until the next note or the end of a rest. Ticked once per client tick
     * while that druid is heard; time stands still while it is not, so its
     * rests carry over from one job to the next.
     */
    public static final class Singer {
        private final Random random;
        private Phrase phrase;
        private int noteIndex;
        private int phraseIndex = -1;
        /** Ticks until the next note, or until the rest is over. */
        private int countdown;
        /** Ticks until the last note of the current phrase has had its length. */
        private int singingLeft;
        private int quietTicks;
        private long voiceSeed;

        public Singer(long seed) {
            random = new Random(seed);
            countdown = between(FIRST_MIN_TICKS, FIRST_MAX_TICKS);
        }

        /**
         * One tick.
         *
         * @param humming  the druid is at its magic and this client hears it
         * @param mayStart no other druid nearby is mid-phrase
         * @return the note to start this tick, or null
         */
        public Note tick(boolean humming, boolean mayStart) {
            if (!humming) {
                if (++quietTicks > BLIP_TICKS) interrupt();
                return null;
            }
            quietTicks = 0;
            if (singingLeft > 0) singingLeft--;
            if (--countdown > 0) return null;
            if (phrase == null) {
                if (!mayStart) {
                    countdown = ANSWER_TICKS;
                    return null;
                }
                startPhrase();
            }
            Note note = phrase.notes().get(noteIndex++);
            countdown = note.ticks();
            if (noteIndex >= phrase.notes().size()) {
                // The last note gets its length, then the rest.
                phrase = null;
                countdown += rest();
            }
            return note;
        }

        /** Mid-phrase, the phrase is dropped and a rest begins; a rest goes on as it was. */
        public void interrupt() {
            if (phrase == null && singingLeft <= 0) return;
            phrase = null;
            singingLeft = 0;
            countdown = rest();
        }

        /** A phrase is under way, its last note included: another druid should not start one. */
        public boolean singing() {
            return singingLeft > 0;
        }

        /** Picks which recording of each voice this phrase uses; the same for all its notes. */
        public long voiceSeed() {
            return voiceSeed;
        }

        /** Index in {@link #PHRASES} of the phrase under way or last sung; -1 before the first. */
        public int phraseIndex() {
            return phraseIndex;
        }

        private void startPhrase() {
            int next;
            if (phraseIndex < 0) {
                next = random.nextInt(PHRASES.size());
            } else {
                // Any but the phrase just sung.
                next = random.nextInt(PHRASES.size() - 1);
                if (next >= phraseIndex) next++;
            }
            phraseIndex = next;
            phrase = PHRASES.get(next);
            noteIndex = 0;
            singingLeft = phrase.ticks();
            voiceSeed = random.nextLong();
        }

        private int rest() {
            return between(REST_MIN_TICKS, REST_MAX_TICKS);
        }

        private int between(int min, int max) {
            return min + random.nextInt(max - min + 1);
        }
    }
}
