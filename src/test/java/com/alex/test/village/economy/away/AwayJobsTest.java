package com.alex.test.village.economy.away;

import com.alex.test.village.villagers.core.Profession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AwayJobsTest {

    @Test
    void everyProfessionHasAnAwayJob() {
        for (Profession profession : Profession.values()) {
            assertNotNull(AwayJobs.kind(profession), profession.name());
            int order = AwayJobs.order(profession);
            assertTrue(order >= 0 && order <= 7, profession + " order " + order);
        }
    }

    @Test
    void foodBeforeTheSmith() {
        assertTrue(AwayJobs.order(Profession.FARMER) < AwayJobs.order(Profession.COOK));
        assertTrue(AwayJobs.order(Profession.RANCHER) < AwayJobs.order(Profession.BUTCHER));
        assertTrue(AwayJobs.order(Profession.BUTCHER) < AwayJobs.order(Profession.COOK));
        assertTrue(AwayJobs.order(Profession.COOK) < AwayJobs.order(Profession.BLACKSMITH));
        assertTrue(AwayJobs.order(Profession.BLACKSMITH) < AwayJobs.order(Profession.ENCHANTER));
    }
}
