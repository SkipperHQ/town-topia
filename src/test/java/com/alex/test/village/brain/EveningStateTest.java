package com.alex.test.village.brain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static com.alex.test.village.brain.EveningSchedule.Phase.DAY;
import static com.alex.test.village.brain.EveningSchedule.Phase.GATHER;
import static com.alex.test.village.brain.EveningSchedule.Phase.NIGHT;
import static com.alex.test.village.brain.EveningSchedule.Phase.WIND_DOWN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EveningStateTest {

    @Test
    void pianoPlaysOncePerNightAndSurvivesReloads() {
        EveningState state = new EveningState();
        state.sync(3, GATHER);
        state.setPlan(EveningPlanner.Plan.BARD, 0);
        assertTrue(state.tryStartBardPiano());
        assertFalse(state.tryStartBardPiano());
        EveningState restored = new EveningState();
        restored.unpack(state.day(), state.packFlags());
        restored.unpackPlan(state.packPlan());
        assertFalse(restored.tryStartBardPiano());
        assertEquals(EveningPlanner.Step.BARD,
                EveningPlanner.stepAt(restored.plan(), restored.sequence(), restored.stage()));
        state.sync(4, GATHER);
        assertTrue(state.tryStartBardPiano());
    }

    @Test
    void olderBardSocializingSavesResumeTheSetWithoutReplayingPiano() {
        EveningState oldSave = new EveningState();
        oldSave.sync(3, GATHER);
        oldSave.setPlan(EveningPlanner.Plan.BARD, 0);
        oldSave.tryStartBardPiano();
        oldSave.advanceStage();
        EveningState restored = new EveningState();
        restored.unpack(oldSave.day(), oldSave.packFlags());
        restored.unpackPlan(oldSave.packPlan());
        assertEquals(0, restored.stage());
        assertEquals(EveningPlanner.Step.BARD,
                EveningPlanner.stepAt(restored.plan(), restored.sequence(), restored.stage()));
        assertFalse(restored.tryStartBardPiano());
    }

    @Test
    void daytimeResetsTheRecordingEvenAfterABackwardsTimeJump() {
        EveningState state = new EveningState();
        state.sync(3, GATHER);
        assertTrue(state.tryStartBardPiano());
        state.sync(3, DAY);
        assertFalse(state.bardPianoPlayed());
        assertTrue(state.tryStartBardPiano());
    }

    private static final UUID TAVERN = UUID.fromString("00000000-0000-0000-0000-00000000aaaa");
    private static final UUID HOUSE  = UUID.fromString("00000000-0000-0000-0000-00000000bbbb");

    @Test
    void theEndOfShiftDepositHappensOncePerEvening() {
        EveningState s = new EveningState();
        s.sync(3, WIND_DOWN);
        assertTrue(s.depositDue());
        s.onDepositStarted();
        s.onDepositFinished();
        s.sync(3, WIND_DOWN);
        s.sync(3, GATHER);
        assertFalse(s.depositDue());
    }

    @Test
    void anInterruptedDepositIsRetriedAtMostOnceMore() {
        EveningState s = new EveningState();
        s.sync(3, WIND_DOWN);
        s.onDepositStarted();
        assertTrue(s.depositDue());
        s.onDepositStarted();
        assertFalse(s.depositDue(), "no endless retries");
    }

    @Test
    void aNewNightStartsAFreshEveningButKeepsTheHomebodyStreak() {
        EveningState s = new EveningState();
        s.sync(3, GATHER);
        s.setPlan(EveningPlanner.Plan.VISIT, 2);
        s.onArrived(HOUSE, 100);
        s.onVisitFinished(HOUSE);
        s.onTavernFull();
        s.startHomebodyStreak(5);
        assertTrue(s.sync(4, WIND_DOWN));
        assertNull(s.plan());
        assertEquals(0, s.visitsDone());
        assertTrue(s.hostsVisited().isEmpty());
        assertFalse(s.tavernFull());
        assertTrue(s.homebodyTonight(), "day 4 is inside the streak");
        s.sync(6, WIND_DOWN);
        assertFalse(s.homebodyTonight(), "the streak ended on day 5");
    }

    @Test
    void daytimeClearsTheEveningEvenOnTheSameDayIndex() {
        EveningState s = new EveningState();
        s.sync(3, GATHER);
        s.setPlan(EveningPlanner.Plan.TAVERN, 0);
        assertTrue(s.sync(3, DAY));
        assertNull(s.plan());
        assertFalse(s.sync(3, DAY), "nothing to clear the second time");
    }

    @Test
    void theArrivalStaysTheSameAfterAnInterruption() {
        EveningState s = new EveningState();
        s.sync(3, GATHER);
        assertTrue(s.onArrived(TAVERN, 1_000));
        // A flee, a chest trip, then back to the same tavern: only the rest counts.
        assertFalse(s.onArrived(TAVERN, 1_600));
        assertEquals(1_000, s.arrivalAt(TAVERN));
        assertEquals(Long.MIN_VALUE, s.arrivalAt(HOUSE));
        s.sync(3, NIGHT);
        assertEquals(1_000, s.arrivalAt(TAVERN), "the same night keeps it");
    }

    @Test
    void visitsCountAndHostsAreNotVisitedTwice() {
        EveningState s = new EveningState();
        s.sync(3, GATHER);
        s.setPlan(EveningPlanner.Plan.VISIT, 2);
        assertTrue(s.visitsLeft());
        s.onArrived(HOUSE, 500);
        s.onVisitFinished(HOUSE);
        assertEquals(1, s.visitsDone());
        assertTrue(s.hostsVisited().contains(HOUSE));
        assertEquals(Long.MIN_VALUE, s.arrivalAt(HOUSE), "the next visit starts its own clock");
        s.onVisitFinished(TAVERN);
        assertFalse(s.visitsLeft());
    }

    @Test
    void aFullVenueAllowsExactlyOneOverflowVisit() {
        EveningState s = new EveningState();
        s.sync(3, GATHER);
        s.setPlan(EveningPlanner.Plan.TAVERN, 0);
        s.allowOverflowVisit();
        assertEquals(1, s.visitsPlanned());
        s.onVisitFinished(HOUSE);
        s.allowOverflowVisit();
        assertFalse(s.visitsLeft(), "no second overflow visit");
    }

    @Test
    void stateSurvivesASaveAndReload() {
        EveningState s = new EveningState();
        s.sync(9, GATHER);
        s.onDepositStarted();
        s.onDepositFinished();
        s.onMealStarted();
        s.onLibraryFull();
        s.setPlan(EveningPlanner.Plan.LIBRARY, 1);
        s.onArrived(TAVERN, 4_242);
        s.setLeaveAt(6_000);

        EveningState loaded = new EveningState();
        loaded.unpack(s.day(), s.packFlags());
        loaded.unpackPlan(s.packPlan());
        loaded.restoreArrival(s.arrivalVenue(), s.arrivalTick(), s.leaveAt());
        loaded.restoreHosts(List.of(HOUSE));
        assertFalse(loaded.sync(9, GATHER), "same evening after reload");
        assertTrue(loaded.depositDone());
        assertTrue(loaded.mealDone());
        assertTrue(loaded.libraryFull());
        assertEquals(EveningPlanner.Plan.LIBRARY, loaded.plan());
        assertEquals(1, loaded.visitsPlanned());
        assertEquals(4_242, loaded.arrivalAt(TAVERN));
        assertEquals(6_000, loaded.leaveAt());
        assertTrue(loaded.hostsVisited().contains(HOUSE));
    }

    @Test
    void theSequenceStageAndStartSurviveAReloadAndTheHabitSpansNights() {
        EveningState s = new EveningState();
        s.sync(9, GATHER);
        s.setPlan(EveningPlanner.Plan.TAVERN, 1);
        s.setSequence(EveningPlanner.Sequence.VISIT_THEN_TAVERN);
        s.advanceStage();
        assertTrue(s.onStarted());
        assertFalse(s.onStarted(), "logged once");
        s.onGoodNight();

        EveningState loaded = new EveningState();
        loaded.unpack(s.day(), s.packFlags());
        loaded.unpackPlan(s.packPlan());
        assertEquals(EveningPlanner.Sequence.VISIT_THEN_TAVERN, loaded.sequence());
        assertEquals(1, loaded.stage());
        assertTrue(loaded.goodNight());
        assertFalse(loaded.onStarted(), "already started before the reload");

        s.setHabit(EveningPlanner.Plan.TAVERN, 5, 10);
        s.sync(10, WIND_DOWN);
        assertEquals(5, s.habitFor(10, EveningPlanner.Plan.TAVERN), "a fresh night keeps the habit");
        assertEquals(0, s.habitFor(11, EveningPlanner.Plan.TAVERN), "only for the night it was meant for");
        assertEquals(EveningPlanner.Sequence.SINGLE, s.sequence(), "a fresh night starts a fresh sequence");
    }

    @Test
    void anOldSaveWithoutAPlanFallsBackToRollingOne() {
        EveningState loaded = new EveningState();
        // Old format: deposit done, meal done, a visit made (bit 4), library tried (bit 64).
        loaded.unpack(9, 1 | 2 | 4 | 64);
        loaded.unpackPlan(0);
        assertNull(loaded.plan());
        assertEquals(0, loaded.visitsDone());
        assertTrue(loaded.depositDone());
        assertEquals(Long.MIN_VALUE, loaded.arrivalTick());
    }
}
