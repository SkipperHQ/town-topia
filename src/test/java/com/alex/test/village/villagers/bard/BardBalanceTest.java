package com.alex.test.village.villagers.bard;

import com.alex.test.village.stats.VillagerSkills;
import com.alex.test.village.villagers.core.Profession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BardBalanceTest {
    @Test
    void performingLevelsTheVisibleBardTrackAndUnlocksMusic() {
        VillagerSkills skills = new VillagerSkills();
        assertEquals(1, skills.level(Profession.BARD));
        assertEquals(1, BardBalance.arrangement(skills.level(Profession.BARD)));

        // Intelligence 100 is far above level 25, so the bard learns at the top speed.
        skills.addIntelligence(100);
        skills.setBardLevelAtLeast(25);
        assertEquals(25, skills.level(Profession.BARD));
        assertTrue(skills.addWorkExperience(Profession.BARD,
                (BardBalance.experienceForLevel(26) - BardBalance.experienceForLevel(25))
                        / skills.learningSpeed(Profession.BARD) + 0.01f));
        assertEquals(26, skills.level(Profession.BARD));
        assertEquals(2, BardBalance.arrangement(skills.level(Profession.BARD)));
    }

    @Test
    void skillImprovesPerformancesWithoutExceedingTheRangeSetting() {
        assertTrue(BardBalance.happinessPerBurst(100) > BardBalance.happinessPerBurst(1));
        assertTrue(BardBalance.sessionCap(100) > BardBalance.sessionCap(1));
        assertEquals(16.0, BardBalance.audienceRadius(1, 32));
        assertEquals(32.0, BardBalance.audienceRadius(100, 32));
        assertEquals(8.0, BardBalance.audienceRadius(100, 8));
    }
}
