package com.alex.test.village.raid;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RaidKidnapTest {

    @Test
    void teamGrowsWithTier() {
        assertEquals(List.of(List.of(RaiderKind.VINDICATOR, RaiderKind.VINDICATOR, RaiderKind.PILLAGER)),
                RaidPlanner.planKidnappers(1));
        assertEquals(List.of(List.of(RaiderKind.VINDICATOR, RaiderKind.VINDICATOR, RaiderKind.PILLAGER,
                RaiderKind.PILLAGER)), RaidPlanner.planKidnappers(2));
        assertEquals(List.of(List.of(RaiderKind.VINDICATOR, RaiderKind.VINDICATOR, RaiderKind.PILLAGER,
                RaiderKind.PILLAGER, RaiderKind.EVOKER)), RaidPlanner.planKidnappers(3));
    }

    @Test
    void theFirstOfTheTeamIsTheSnatcher() {
        for (int tier = 1; tier <= 3; tier++) {
            assertEquals(RaiderKind.VINDICATOR, RaidPlanner.planKidnappers(tier).get(0).get(0));
        }
    }

    @Test
    void aVillagerTakenIsAlwaysADefeat() {
        assertEquals(RaidResult.DEFEAT, RaidResult.grade(true, 0, 0, 1, 30));
        assertTrue(RaidResult.grade(true, 0, 0, 0, 30).isWin());
    }
}
