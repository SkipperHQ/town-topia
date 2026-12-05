package com.alex.test.village.brain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VillagerPauseTest {

    private final UUID villager = UUID.randomUUID();

    @AfterEach
    void clear() {
        VillagerPause.clear();
    }

    @Test
    void aClaimLapsesOnTimeWhenNobodyIsPaused() {
        assertFalse(VillagerPause.lapsed(villager, 100, 99));
        assertTrue(VillagerPause.lapsed(villager, 100, 100));
        assertFalse(VillagerPause.stale(villager, 0, 40, 40));
        assertTrue(VillagerPause.stale(villager, 0, 40, 41));
    }

    @Test
    void aPausedOwnerKeepsItsClaimsHoweverLongThePause() {
        VillagerPause.start(villager);
        assertFalse(VillagerPause.lapsed(villager, 100, 5_000));
        assertFalse(VillagerPause.stale(villager, 0, 40, 5_000));
    }

    @Test
    void theCoverOutlastsThePauseByTheGraceOnly() {
        VillagerPause.start(villager);
        VillagerPause.end(villager, 1_000);
        assertTrue(VillagerPause.covers(villager, 1_000 + VillagerPause.GRACE_TICKS));
        assertFalse(VillagerPause.covers(villager, 1_000 + VillagerPause.GRACE_TICKS + 1));
        assertTrue(VillagerPause.stale(villager, 0, 40, 1_000 + VillagerPause.GRACE_TICKS + 1));
    }

    @Test
    void aVillagerThatGaveUpOrLeftHasNoCover() {
        VillagerPause.start(villager);
        VillagerPause.forget(villager);
        assertTrue(VillagerPause.lapsed(villager, 100, 200));
    }

    @Test
    void endingAPauseThatNeverStartedCoversNothing() {
        VillagerPause.end(villager, 1_000);
        assertFalse(VillagerPause.covers(villager, 1_000));
    }

    @Test
    void anotherVillagersPauseCoversOnlyItself() {
        VillagerPause.start(UUID.randomUUID());
        assertTrue(VillagerPause.lapsed(villager, 100, 200));
    }
}
