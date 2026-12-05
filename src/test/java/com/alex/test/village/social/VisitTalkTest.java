package com.alex.test.village.social;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisitTalkTest {

    @Test
    void visitChatsAreFourteenToEighteenIconsInTurnsAboutTwoOrThreeTopics() {
        Random r = new Random(5);
        for (int i = 0; i < 2_000; i++) {
            boolean greet = r.nextBoolean();
            List<ThoughtIcon> topics = r.nextBoolean()
                    ? List.of(ThoughtIcon.TOPIC_FOOD, ThoughtIcon.TOPIC_MAYOR, ThoughtIcon.TOPIC_HOME)
                    : List.of(ThoughtIcon.TOPIC_SMITHING, ThoughtIcon.TOPIC_WEATHER);
            ConversationScript s = VisitTalk.script(topics, new Random(r.nextLong()), greet);
            assertTrue(s.size() >= VisitTalk.MIN_LINES && s.size() <= VisitTalk.MAX_LINES, "size " + s.size());
            for (int line = 0; line < s.size(); line++) {
                assertEquals(line % 2 == 0, s.line(line).initiator(), "the guest and host take turns");
            }
            assertTrue(s.topics().size() == 2 || s.topics().size() == 3, "topics " + s.topics());
            ThoughtIcon last = s.line(s.size() - 1).icon();
            assertTrue(last == ThoughtIcon.EMOTE_GRATITUDE || last == ThoughtIcon.EMOTE_LAUGHTER);
            if (greet) {
                assertEquals(ThoughtIcon.EMOTE_GREETING, s.line(0).icon());
                assertEquals(ThoughtIcon.EMOTE_GREETING, s.line(1).icon());
            }
            // The first topic opens the talk (after any hello).
            assertEquals(topics.get(0), s.line(greet ? 2 : 0).icon());
            assertTrue(s.durationTicks() >= s.size() * VisitTalk.LINE_TICKS);
        }
    }

    @Test
    void pausesSitBetweenTurnsAndPlaybackFindsEachLine() {
        ConversationScript s = VisitTalk.script(List.of(ThoughtIcon.TOPIC_FOOD, ThoughtIcon.TOPIC_HOME),
                new Random(1), false);
        for (int i = 0; i < s.size(); i++) {
            int start = s.startTick(i);
            assertEquals(i, s.indexAt(start));
            assertEquals(i, s.indexAt(start + s.lineTicks() - 1));
        }
        assertEquals(-1, s.indexAt(s.durationTicks() + 5));
    }
}
