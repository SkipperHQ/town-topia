package com.alex.test.village.visitors;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NomadArrivalRulesTest {
    @Test
    void seededProbesStayInsideBandAndVarySidesAndPositions() {
        int minX = -30, maxX = 69, minZ = 10, maxZ = 49, band = 3;
        Set<String> sides = new HashSet<>();
        Set<String> positions = new HashSet<>();
        for (long seed = 0; seed < 128; seed++) {
            Random random = new Random(seed);
            NomadSpawnRules.Probe pos = NomadSpawnRules.perimeterProbe(
                    minX, maxX, minZ, maxZ, band, random::nextInt);
            assertTrue(pos.x() >= minX && pos.x() <= maxX);
            assertTrue(pos.z() >= minZ && pos.z() <= maxZ);
            int edge = Math.min(Math.min(pos.x() - minX, maxX - pos.x()),
                    Math.min(pos.z() - minZ, maxZ - pos.z()));
            assertTrue(edge >= 0 && edge <= band);
            positions.add(pos.x() + "," + pos.z());
            if (pos.z() - minZ <= band) sides.add("N");
            if (maxZ - pos.z() <= band) sides.add("S");
            if (pos.x() - minX <= band) sides.add("W");
            if (maxX - pos.x() <= band) sides.add("E");
        }
        assertTrue(sides.size() == 4, "all four sides should occur across controlled seeds");
        assertTrue(positions.size() > 32, "seeds should not collapse onto a few positions");
    }
}
