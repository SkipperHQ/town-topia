package com.alex.test.village.villagers.cook;

import com.alex.test.animation.VillagerAnimationState;
import com.alex.test.village.villagers.cook.CookMoves.Opener;
import com.alex.test.village.villagers.cook.CookMoves.Piece;
import com.alex.test.village.villagers.cook.CookMoves.Station;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CookMovesTest {

    private static final List<VillagerAnimationState> HEAT_WAITS = List.of(
            VillagerAnimationState.COOK_WAIT_PEEK, VillagerAnimationState.COOK_WAIT_HIPS,
            VillagerAnimationState.COOK_WAIT_SPOON, VillagerAnimationState.COOK_WAIT_TIDY,
            VillagerAnimationState.COOK_WAIT_SMOKE);

    /** The tick a once move ends on. */
    private static int end(Piece piece) {
        return piece.start() + CookMoves.pieceTicks(piece.clip(), piece.speed());
    }

    private static Piece last(List<Piece> pieces) {
        return pieces.get(pieces.size() - 1);
    }

    /** Every plan: something to play, the first move at tick 0, the rest in time order. */
    private static List<Piece> checked(List<Piece> pieces) {
        assertFalse(pieces.isEmpty());
        assertEquals(0, pieces.get(0).start());
        for (int i = 1; i < pieces.size(); i++) {
            assertTrue(pieces.get(i).start() > pieces.get(i - 1).start(), "out of order at " + i + ": " + pieces);
        }
        return pieces;
    }

    private static List<Piece> heat(Station station, int ticks, boolean light, long seed) {
        return checked(CookMoves.plan(station, null, ticks, light, false, Opener.NONE, false, new Random(seed)));
    }

    private static List<Piece> table(int ticks, Opener opener, boolean present) {
        return checked(CookMoves.plan(Station.TABLE, VillagerAnimationState.COOK_KNEAD, ticks, false, false,
                opener, present, new Random(0)));
    }

    @Test
    void furnaceBatchEndsWithTakeOnTheLastTick() {
        List<Piece> pieces = heat(Station.FURNACE, 400, true, 1);
        assertEquals(VillagerAnimationState.COOK_FIRE_LIGHT, pieces.get(0).clip());
        assertEquals(VillagerAnimationState.COOK_LOAD, pieces.get(1).clip());
        assertEquals(VillagerAnimationState.COOK_TAKE, last(pieces).clip());
        assertEquals(400, end(last(pieces)));
    }

    @Test
    void smokerTopLevelSqueezes() {
        List<Piece> pieces = heat(Station.SMOKER, 160, true, 1);
        for (Piece piece : pieces) {
            assertFalse(HEAT_WAITS.contains(piece.clip()), "a wait in " + pieces);
            assertTrue(piece.speed() <= CookMoves.MAX_SQUEEZE + 1e-6f, "too fast: " + piece);
        }
        assertEquals(VillagerAnimationState.COOK_TAKE, last(pieces).clip());
        assertEquals(160, end(last(pieces)));
    }

    @Test
    void waitsNeverRepeat() {
        for (long seed = 0; seed <= 50; seed++) {
            List<Piece> pieces = heat(Station.FURNACE, 400, false, seed);
            for (int i = 0; i < pieces.size(); i++) {
                VillagerAnimationState clip = pieces.get(i).clip();
                assertNotEquals(VillagerAnimationState.COOK_WAIT_SMOKE, clip, "seed " + seed);
                if (i > 0 && HEAT_WAITS.contains(clip)) {
                    assertNotEquals(pieces.get(i - 1).clip(), clip, "seed " + seed + ": " + pieces);
                }
            }
        }
    }

    @Test
    void smokerMayWaveSmoke() {
        boolean waved = false;
        for (long seed = 0; seed < 100 && !waved; seed++) {
            waved = heat(Station.SMOKER, 200, false, seed).stream()
                    .anyMatch(piece -> piece.clip() == VillagerAnimationState.COOK_WAIT_SMOKE);
        }
        assertTrue(waved);
    }

    @Test
    void tinyBatchOnlyTake() {
        List<Piece> pieces = heat(Station.FURNACE, 40, true, 1);
        assertEquals(1, pieces.size());
        assertEquals(VillagerAnimationState.COOK_TAKE, pieces.get(0).clip());
        assertEquals(40, end(pieces.get(0)));
    }

    @Test
    void openerDroppedWhenTight() {
        List<Piece> pieces = table(80, Opener.SLEEVES, false);
        assertEquals(VillagerAnimationState.COOK_KNEAD, pieces.get(0).clip());
    }

    @Test
    void tableLoopFitsWholeLoops() {
        List<Piece> pieces = table(100, Opener.NONE, false);
        assertEquals(1, pieces.size());
        assertEquals(VillagerAnimationState.COOK_KNEAD, pieces.get(0).clip());
        assertEquals(90f / 92f, pieces.get(0).speed(), 1e-6f);
    }

    @Test
    void presentIsLast() {
        List<Piece> pieces = table(100, Opener.NONE, true);
        assertEquals(2, pieces.size());
        assertEquals(VillagerAnimationState.COOK_KNEAD, pieces.get(0).clip());
        assertEquals(1f, pieces.get(0).speed(), 1e-6f);
        assertEquals(VillagerAnimationState.COOK_PRESENT, pieces.get(1).clip());
        assertEquals(100, end(pieces.get(1)));
    }

    @Test
    void presentKeptForFastCooks() {
        // A level 100 cook's table batch: the present still ends on the last tick.
        List<Piece> pieces = table(80, Opener.NONE, true);
        assertEquals(VillagerAnimationState.COOK_PRESENT, last(pieces).clip());
        assertEquals(80, end(last(pieces)));
        assertEquals(2, pieces.size());
        assertEquals(VillagerAnimationState.COOK_KNEAD, pieces.get(0).clip());
        assertTrue(last(pieces).start() - pieces.get(0).start() >= 12, "dish under 12 ticks: " + pieces);

        // Under 12 ticks for the dish: the present alone, starting late, nothing before it.
        List<Piece> late = CookMoves.plan(Station.TABLE, VillagerAnimationState.COOK_KNEAD, 70, false, false,
                Opener.NONE, true, new Random(0));
        assertEquals(1, late.size());
        assertEquals(VillagerAnimationState.COOK_PRESENT, late.get(0).clip());
        assertEquals(10, late.get(0).start());
        assertEquals(70, end(late.get(0)));

        // Shorter than the present itself: no present.
        assertTrue(table(50, Opener.NONE, true).stream()
                .noneMatch(piece -> piece.clip() == VillagerAnimationState.COOK_PRESENT));
    }

    @Test
    void dishLoopNeverOverSqueeze() {
        // round(48 / 90) = 1 loop would knead at 1.9x after the kiss: one loop fewer, full speed, cut.
        List<Piece> kiss = table(100, Opener.KISS, false);
        assertEquals(VillagerAnimationState.COOK_KISS, kiss.get(0).clip());
        assertEquals(VillagerAnimationState.COOK_KNEAD, kiss.get(1).clip());
        assertEquals(1f, kiss.get(1).speed(), 1e-6f);
        for (int ticks = 80; ticks <= 100; ticks++) {
            for (Opener opener : Opener.values()) {
                for (boolean present : new boolean[] {false, true}) {
                    for (Piece piece : table(ticks, opener, present)) {
                        if (piece.clip() == VillagerAnimationState.COOK_KNEAD) {
                            assertTrue(piece.speed() <= CookMoves.MAX_SQUEEZE + 1e-6f, ticks + " " + opener + ": " + piece);
                        }
                    }
                }
            }
        }
    }

    @Test
    void campfireAlternates() {
        List<Piece> pieces = checked(CookMoves.plan(Station.CAMPFIRE, null, 1200, false, false, Opener.NONE,
                false, new Random(0)));
        assertEquals(VillagerAnimationState.COOK_CAMP_LAY, pieces.get(0).clip());
        assertEquals(VillagerAnimationState.COOK_CAMP_TAKE, last(pieces).clip());
        assertEquals(1200, end(last(pieces)));
        assertTrue(pieces.stream().anyMatch(piece -> piece.clip() == VillagerAnimationState.COOK_CAMP_TURN));
        for (int i = 1; i < pieces.size(); i++) {
            assertFalse(pieces.get(i).clip() == VillagerAnimationState.COOK_CAMP_TURN
                    && pieces.get(i - 1).clip() == VillagerAnimationState.COOK_CAMP_TURN, "two turns: " + pieces);
        }
    }

    @Test
    void tableClipMapping() {
        assertEquals(VillagerAnimationState.COOK_KNEAD, CookMoves.tableClip("bread"));
        assertEquals(VillagerAnimationState.COOK_COOKIES, CookMoves.tableClip("cookie"));
        assertEquals(VillagerAnimationState.COOK_WHISK, CookMoves.tableClip("cake"));
        assertEquals(VillagerAnimationState.COOK_PIE, CookMoves.tableClip("pumpkin_pie"));
        assertEquals(VillagerAnimationState.COOK_CHOP_STIR, CookMoves.tableClip("mushroom_stew"));
        assertEquals(VillagerAnimationState.COOK_CHOP_STIR, CookMoves.tableClip("beetroot_soup"));
        assertEquals(VillagerAnimationState.COOK_GILD, CookMoves.tableClip("golden_carrot"));
        assertEquals(VillagerAnimationState.COOK_GILD, CookMoves.tableClip("golden_apple"));
        assertEquals(VillagerAnimationState.COOK_WHITTLE, CookMoves.tableClip("bowl"));
        assertEquals(VillagerAnimationState.COOK_WHITTLE, CookMoves.tableClip("oak_planks"));
        assertEquals(VillagerAnimationState.COOK_PRESS_CANE, CookMoves.tableClip("sugar"));
        assertEquals(VillagerAnimationState.CRAFT_TABLE, CookMoves.tableClip("dried_kelp"));
    }
}
