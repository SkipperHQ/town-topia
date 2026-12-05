package com.alex.test.village.villagers.builder.copy;

import com.alex.test.village.villagers.builder.copy.LandView.Bare;
import com.alex.test.village.villagers.builder.copy.LandView.Group;
import com.alex.test.village.villagers.builder.copy.PlacedJudge.Judgement;
import com.alex.test.village.villagers.builder.copy.PlacedJudge.Reason;
import com.alex.test.village.villagers.builder.copy.PlacedJudge.Rules;
import com.alex.test.village.villagers.builder.copy.PlacedJudge.Verdict;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The toy worlds of the design (docs/plans/2026-10-23-builder-copy-placed-blocks-design.md):
 * each case a builder or the world could make, and what the copy should think of it.
 */
class PlacedJudgeTest {

    /** The house's lowest floor: its room tiles stand at y 1 on the ground at y 0. */
    private static final int FLOOR = 0;

    /**
     * A brick house on flat land: walls at x 0 and 6 and z 0 and 6 from y 1 to 4, a plank roof
     * over all of it at y 5. The footprint is the rooms and those walls.
     */
    private static ToyLand house() {
        return new ToyLand().footprint(0, 0, 6, 6)
                .fill(0, 1, 0, 6, 4, 0, Group.BUILT)
                .fill(0, 1, 6, 6, 4, 6, Group.BUILT)
                .fill(0, 1, 0, 0, 4, 6, Group.BUILT)
                .fill(6, 1, 0, 6, 4, 6, Group.BUILT)
                .fill(0, 5, 0, 6, 5, 6, Group.BUILT);
    }

    private static Judgement judge(LandView land, int x, int y, int z) {
        return PlacedJudge.judge(land, x, y, z, FLOOR, true, Rules.all());
    }

    private static void expect(Verdict verdict, Reason reason, Judgement judgement) {
        assertEquals(verdict + " " + reason, judgement.verdict() + " " + judgement.reason());
    }

    // =========================================================================
    // What the player reported: stone in walls and chimneys
    // =========================================================================

    @Test
    void stoneAndDioriteInABrickWallOnAFlatWorldArePlaced() {
        ToyLand land = house().rock(2, 3, 0).rock(4, 2, 0);
        expect(Verdict.PLACED, Reason.BARE_AIR, judge(land, 2, 3, 0));
        expect(Verdict.PLACED, Reason.BARE_AIR, judge(land, 4, 2, 0));
        // Switched off: exactly today's copy.
        expect(Verdict.TODAY, Reason.RULE_OFF, PlacedJudge.judge(land, 2, 3, 0, FLOOR, true, Rules.old()));
    }

    @Test
    void aChimneyWithAStoneRowComesWhole() {
        ToyLand land = house().fill(7, 1, 3, 7, 10, 3, Group.BUILT).rock(7, 6, 3).rock(7, 9, 3);
        expect(Verdict.PLACED, Reason.BARE_AIR, judge(land, 7, 6, 3));
        expect(Verdict.PLACED, Reason.BARE_AIR, judge(land, 7, 9, 3));
    }

    // =========================================================================
    // What must stay out: the world's own land
    // =========================================================================

    @Test
    void aHillBehindTheHouseIsTheWorldsButItsOwnStoneWallIsPlaced() {
        ToyLand land = house().bareTop(8, 0, 12, 6, 6).fill(8, 1, 0, 12, 6, 6, Group.ROCK).rock(6, 2, 3);
        expect(Verdict.WORLD, Reason.BARE_SOLID, judge(land, 9, 3, 3));
        expect(Verdict.WORLD, Reason.BARE_SOLID, judge(land, 8, 6, 3));
        expect(Verdict.PLACED, Reason.BARE_AIR, judge(land, 6, 2, 3));
    }

    @Test
    void aHillInAnOldChunkKeepsTodaysRuleWhenTheLandIsNotTrusted() {
        // The generator now says air where an older version made this hill.
        ToyLand land = house().fill(8, 1, 0, 12, 6, 6, Group.ROCK);
        expect(Verdict.TODAY, Reason.NOT_TRUSTED, PlacedJudge.judge(land, 9, 3, 3, FLOOR, false, Rules.all()));
        // Why the vote matters: without it the hill would come along.
        expect(Verdict.PLACED, Reason.BARE_AIR,
                PlacedJudge.judge(land, 9, 3, 3, FLOOR, false, new Rules(true, true, false, true, true)));
    }

    @Test
    void aDirtMoundBesideTheHouseIsLandscaping() {
        ToyLand land = house().soil(9, 1, 3).soil(9, 2, 3).soil(10, 1, 3);
        expect(Verdict.WORLD, Reason.SOIL_ON_LAND, judge(land, 9, 2, 3));
        expect(Verdict.WORLD, Reason.SOIL_ON_LAND, judge(land, 10, 1, 3));
        // Without the soil rule the bare land alone calls it placed.
        expect(Verdict.PLACED, Reason.BARE_AIR,
                PlacedJudge.judge(land, 9, 2, 3, FLOOR, true, new Rules(true, false, true, true, true)));
    }

    @Test
    void soilOnTheWorldsRockIsLandscapingButOnAPlacedPillarItIsPlaced() {
        ToyLand land = house()
                .bareTop(9, 3, 9, 3, 3).fill(9, 1, 3, 9, 3, 3, Group.ROCK).soil(9, 4, 3)
                .fill(11, 1, 3, 11, 3, 3, Group.ROCK).soil(11, 4, 3);
        expect(Verdict.WORLD, Reason.SOIL_ON_LAND, judge(land, 9, 4, 3));
        expect(Verdict.PLACED, Reason.SOIL_OFF_LAND, judge(land, 11, 4, 3));
    }

    @Test
    void soilOnSolidNaturalGroundIsLandscapingButFloatingSoilIsPlaced() {
        ToyLand land = house().solidNever(9, 0, 3).soil(9, 1, 3).soil(11, 3, 3);
        expect(Verdict.WORLD, Reason.SOIL_ON_LAND, judge(land, 9, 1, 3));
        expect(Verdict.PLACED, Reason.SOIL_OFF_LAND, judge(land, 11, 3, 3));
    }

    @Test
    void soilOnALogWallIsPlacedButOnATreeTrunkItIsLandscaping() {
        ToyLand land = house().buildLog(9, 1, 3).soil(9, 2, 3).put(11, 1, 3, Group.LOG).soil(11, 2, 3);
        expect(Verdict.PLACED, Reason.SOIL_OFF_LAND, judge(land, 9, 2, 3));
        expect(Verdict.WORLD, Reason.SOIL_ON_LAND, judge(land, 11, 2, 3));
    }

    // =========================================================================
    // Soil that is part of the building
    // =========================================================================

    @Test
    void aTurfRoofIsPlacedOverTheRoomsAndOverTheEaves() {
        ToyLand land = house().soil(3, 6, 3).built(-1, 5, 3).soil(-1, 6, 3);
        expect(Verdict.PLACED, Reason.SOIL_OFF_LAND, judge(land, 3, 6, 3));
        expect(Verdict.PLACED, Reason.SOIL_OFF_LAND, judge(land, -1, 6, 3));
    }

    @Test
    void plantersArePlacedOnAPlankFloorAndOnADirtFloor() {
        ToyLand land = house().built(2, 0, 2).soil(2, 1, 2).soil(4, 1, 4);
        expect(Verdict.PLACED, Reason.SOIL_OFF_LAND, judge(land, 2, 1, 2));
        expect(Verdict.PLACED, Reason.SOIL_INSIDE_WALLS, judge(land, 4, 1, 4));
    }

    @Test
    void aDirtHutComesWholeAndItsOuterLayerOnlyUnderTheEaves() {
        // Dirt walls, a plank roof, a dirt gable on the roof, eaves only along x -1 for z 0..3,
        // and an outer dirt layer along x -1.
        ToyLand land = new ToyLand().footprint(0, 0, 6, 6)
                .fill(0, 1, 0, 6, 4, 0, Group.SOIL)
                .fill(0, 1, 6, 6, 4, 6, Group.SOIL)
                .fill(0, 1, 0, 0, 4, 6, Group.SOIL)
                .fill(6, 1, 0, 6, 4, 6, Group.SOIL)
                .fill(0, 5, 0, 6, 5, 6, Group.BUILT)
                .soil(3, 6, 0)
                .fill(-1, 5, 0, -1, 5, 3, Group.BUILT)
                .fill(-1, 1, 0, -1, 4, 6, Group.SOIL);
        expect(Verdict.PLACED, Reason.SOIL_INSIDE_WALLS, judge(land, 3, 2, 0));
        expect(Verdict.PLACED, Reason.SOIL_OFF_LAND, judge(land, 3, 6, 0));
        expect(Verdict.PLACED, Reason.SOIL_UNDER_BUILDING, judge(land, -1, 2, 3));
        expect(Verdict.WORLD, Reason.SOIL_ON_LAND, judge(land, -1, 2, 5));
    }

    // =========================================================================
    // At or below the floor nothing changes
    // =========================================================================

    @Test
    void aRaisedPlatformUnderTheFloorKeepsTodaysRule() {
        int floor = 3;
        ToyLand land = house().fill(0, 1, 0, 6, 3, 6, Group.ROCK).rock(2, 4, 0);
        expect(Verdict.TODAY, Reason.AT_OR_BELOW_FLOOR, PlacedJudge.judge(land, 3, 2, 3, floor, true, Rules.all()));
        expect(Verdict.TODAY, Reason.AT_OR_BELOW_FLOOR, PlacedJudge.judge(land, 3, 3, 3, floor, true, Rules.all()));
        expect(Verdict.PLACED, Reason.BARE_AIR, PlacedJudge.judge(land, 2, 4, 0, floor, true, Rules.all()));
    }

    @Test
    void aBuildingWithNoDetectedFloorKeepsTodaysRule() {
        ToyLand land = house().rock(2, 3, 0);
        expect(Verdict.TODAY, Reason.NO_FLOOR,
                PlacedJudge.judge(land, 2, 3, 0, PlacedJudge.NO_FLOOR, true, Rules.all()));
    }

    // =========================================================================
    // Water, ice, snow, sand and caves
    // =========================================================================

    @Test
    void aStonePierInALakeIsPlacedAndTheLakeIceIsTheWorlds() {
        int floor = -1;
        ToyLand land = new ToyLand().bareLake(10, 0, 14, 6, -3, 0).fill(10, -2, 0, 14, 0, 6, Group.NEVER)
                .rock(11, 0, 3).put(12, 0, 3, Group.FROZEN).rock(11, 1, 3);
        expect(Verdict.PLACED, Reason.BARE_FLUID, PlacedJudge.judge(land, 11, 0, 3, floor, true, Rules.all()));
        expect(Verdict.WORLD, Reason.FROZEN_OVER_FLUID, PlacedJudge.judge(land, 12, 0, 3, floor, true, Rules.all()));
        expect(Verdict.PLACED, Reason.BARE_AIR, PlacedJudge.judge(land, 11, 1, 3, floor, true, Rules.all()));
    }

    @Test
    void anIglooIsPlaced() {
        ToyLand land = house().fill(0, 1, 0, 6, 4, 0, Group.FROZEN);
        expect(Verdict.PLACED, Reason.BARE_AIR, judge(land, 2, 2, 0));
    }

    @Test
    void aSandstoneWallIsPlacedButDesertRockUnderSandIsTheWorlds() {
        ToyLand land = house().put(2, 2, 0, Group.SANDSTONE)
                .bareTop(9, 3, 9, 3, 4).put(9, 2, 3, Group.SANDSTONE).soil(9, 3, 3).soil(9, 4, 3)
                .put(9, 1, 3, Group.SANDSTONE);
        expect(Verdict.PLACED, Reason.BARE_AIR, judge(land, 2, 2, 0));
        expect(Verdict.WORLD, Reason.BARE_SOLID, judge(land, 9, 2, 3));
        expect(Verdict.WORLD, Reason.BARE_SOLID, judge(land, 9, 4, 3));
    }

    @Test
    void aStoneWallInACaveIsPlacedButTheCaveWallsAreTheWorlds() {
        int floor = 4;
        ToyLand land = new ToyLand().bareTop(20, 0, 30, 10, 20).fill(20, 1, 0, 30, 20, 10, Group.ROCK)
                .fill(22, 5, 3, 26, 8, 6, Group.NEVER);
        for (int x = 22; x <= 26; x++) {
            for (int y = 5; y <= 8; y++) {
                for (int z = 3; z <= 6; z++) land.bareCell(x, y, z, Bare.AIR);
            }
        }
        land.rock(24, 6, 4);
        expect(Verdict.PLACED, Reason.BARE_AIR, PlacedJudge.judge(land, 24, 6, 4, floor, true, Rules.all()));
        expect(Verdict.WORLD, Reason.BARE_SOLID, PlacedJudge.judge(land, 21, 6, 4, floor, true, Rules.all()));
    }

    // =========================================================================
    // No opinion
    // =========================================================================

    @Test
    void noAnswerFromTheGeneratorKeepsTodaysRule() {
        ToyLand land = house().rock(2, 3, 0).unknownBare(2, 0);
        expect(Verdict.TODAY, Reason.BARE_UNKNOWN, judge(land, 2, 3, 0));
    }

    @Test
    void blocksThatAreNotLandKeepTodaysRule() {
        // Dripstone, mushroom blocks, plants, water: never part of a copy, even placed.
        ToyLand land = house().air(3, 6, 3).put(2, 6, 3, Group.LOG);
        expect(Verdict.TODAY, Reason.NOT_LAND, judge(land, 3, 6, 3));
        expect(Verdict.TODAY, Reason.NOT_LAND, judge(land, 2, 6, 3));
        expect(Verdict.TODAY, Reason.NOT_LAND, judge(land, 2, 2, 0));
    }

    @Test
    void anUnloadedChunkKeepsTodaysRule() {
        ToyLand land = house().unloadedFrom(5);
        expect(Verdict.TODAY, Reason.UNLOADED, judge(land, 5, 2, 0));
    }

    // =========================================================================
    // Round 5: blocks remembered as placed
    // =========================================================================

    @Test
    void aStoneWallWhereAHillWasDugOutIsPlacedOnlyWhenRemembered() {
        // The bare land is a hill here; the player dug it away and built a wall of its stone.
        ToyLand land = house().bareTop(8, 0, 12, 6, 6).rock(9, 3, 3).rock(9, 4, 3).remember(9, 4, 3);
        expect(Verdict.WORLD, Reason.BARE_SOLID, judge(land, 9, 3, 3));
        expect(Verdict.PLACED, Reason.REMEMBERED, judge(land, 9, 4, 3));
        expect(Verdict.WORLD, Reason.BARE_SOLID,
                PlacedJudge.judge(land, 9, 4, 3, FLOOR, true, new Rules(true, true, true, false, true)));
    }

    @Test
    void aRememberedBlockNeedsNoTrustedLand() {
        ToyLand land = house().rock(2, 3, 0).remember(2, 3, 0).rock(4, 2, 0);
        expect(Verdict.PLACED, Reason.REMEMBERED, PlacedJudge.judge(land, 2, 3, 0, FLOOR, false, Rules.all()));
        expect(Verdict.TODAY, Reason.NOT_TRUSTED, PlacedJudge.judge(land, 4, 2, 0, FLOOR, false, Rules.all()));
    }

    @Test
    void aRememberedDirtMoundIsStillLandscaping() {
        ToyLand land = house().soil(9, 1, 3).soil(9, 2, 3).remember(9, 1, 3).remember(9, 2, 3);
        expect(Verdict.WORLD, Reason.SOIL_ON_LAND, judge(land, 9, 2, 3));
    }

    @Test
    void aRememberedBlockAtTheFloorKeepsTodaysRule() {
        ToyLand land = house().rock(3, 0, 3).remember(3, 0, 3);
        expect(Verdict.TODAY, Reason.AT_OR_BELOW_FLOOR, judge(land, 3, 0, 3));
    }

    // =========================================================================
    // Round 7: terracotta, infested stone, packed and blue ice the world made
    // =========================================================================

    @Test
    void aMesaIsTheWorldsAtAnyHeight() {
        ToyLand land = house().bareTop(8, 0, 12, 6, 6).fill(8, -2, 0, 12, 6, 6, Group.LOOKALIKE).soil(9, 7, 3);
        expect(Verdict.WORLD, Reason.BARE_SOLID, judge(land, 9, 3, 3));
        expect(Verdict.WORLD, Reason.BARE_SOLID, judge(land, 9, -1, 3));
        // Grass on the mesa top stands on the world's land.
        expect(Verdict.WORLD, Reason.SOIL_ON_LAND, judge(land, 9, 7, 3));
        // copyland off leaves the lookalike rule on.
        expect(Verdict.WORLD, Reason.BARE_SOLID,
                PlacedJudge.judge(land, 9, 3, 3, FLOOR, true, new Rules(false, true, true, true, true)));
    }

    @Test
    void aTerracottaWallStaysBuilding() {
        ToyLand land = house().put(2, 3, 0, Group.LOOKALIKE);
        expect(Verdict.TODAY, Reason.STAYS_BUILT, judge(land, 2, 3, 0));
    }

    @Test
    void anIcebergUnderTheWaterlineIsTheWorldsButATerracottaPierStays() {
        ToyLand land = house().bareLake(10, 0, 14, 6, -4, 0)
                .put(11, 0, 3, Group.HARD_ICE).put(11, 2, 3, Group.HARD_ICE).put(13, -1, 3, Group.LOOKALIKE);
        expect(Verdict.WORLD, Reason.FROZEN_OVER_FLUID, judge(land, 11, 0, 3));
        // Above the water the bare land is air: the old rule (building).
        expect(Verdict.TODAY, Reason.STAYS_BUILT, judge(land, 11, 2, 3));
        expect(Verdict.TODAY, Reason.STAYS_BUILT, judge(land, 13, -1, 3));
    }

    @Test
    void aLookalikeKeepsTodaysRuleWhenSwitchedOffUntrustedOrWithNoFloor() {
        ToyLand land = house().bareTop(8, 0, 12, 6, 6).fill(8, 1, 0, 12, 6, 6, Group.LOOKALIKE);
        expect(Verdict.TODAY, Reason.RULE_OFF,
                PlacedJudge.judge(land, 9, 3, 3, FLOOR, true, new Rules(true, true, true, true, false)));
        expect(Verdict.TODAY, Reason.NOT_TRUSTED, PlacedJudge.judge(land, 9, 3, 3, FLOOR, false, Rules.all()));
        expect(Verdict.TODAY, Reason.NO_FLOOR,
                PlacedJudge.judge(land, 9, 3, 3, PlacedJudge.NO_FLOOR, true, Rules.all()));
    }

    @Test
    void aRememberedTerracottaWallInAMesaIsPlaced() {
        ToyLand land = house().bareTop(8, 0, 12, 6, 6).put(9, 3, 3, Group.LOOKALIKE).remember(9, 3, 3);
        expect(Verdict.PLACED, Reason.REMEMBERED, judge(land, 9, 3, 3));
    }
}
