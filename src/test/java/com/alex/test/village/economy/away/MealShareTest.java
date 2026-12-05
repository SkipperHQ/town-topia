package com.alex.test.village.economy.away;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MealShareTest {

    /** Taste: the most filling food first. */
    private static final MealShare.Taste FILLING = (eater, food, hunger) -> food.fill;

    private static MealShare.Food shared(float fill, int count) {
        return new MealShare.Food(MealShare.SHARED, fill, false, false, count, null);
    }

    private static int servingsOf(List<MealShare.Serving> served, int eater) {
        int count = 0;
        for (MealShare.Serving serving : served) {
            if (serving.eater() == eater) count++;
        }
        return count;
    }

    @Test
    void shortFoodIsShared() {
        // Three hungry villagers, four loaves: nobody is left with nothing.
        float[] hunger = {10f, 20f, 30f};
        float[] target = {90f, 90f, 90f};
        List<MealShare.Food> foods = new ArrayList<>(List.of(shared(40f, 4)));
        List<MealShare.Serving> served = MealShare.serve(hunger, target, new int[] {1, 1, 1}, foods, FILLING);
        assertEquals(4, served.size());
        for (int eater = 0; eater < 3; eater++) assertTrue(servingsOf(served, eater) >= 1, "eater " + eater);
        // The hungriest went first, so the fourth loaf went to it again.
        assertEquals(2, servingsOf(served, 0));
        assertEquals(0, foods.get(0).count);
    }

    @Test
    void eatsUpToTarget() {
        float[] hunger = {50f};
        float[] target = {90f};
        MealShare.Food bread = shared(40f, 10);
        List<MealShare.Serving> served = MealShare.serve(hunger, target, new int[] {1}, List.of(bread), FILLING);
        assertEquals(1, served.size());
        assertEquals(90f, hunger[0], 0.001f);
        assertEquals(9, bread.count);
    }

    @Test
    void notHungryEatsNothing() {
        float[] hunger = {95f};
        float[] target = {-1f};
        List<MealShare.Serving> served = MealShare.serve(hunger, target, new int[] {1},
                List.of(shared(40f, 10)), FILLING);
        assertTrue(served.isEmpty());
    }

    @Test
    void ownPackFirst() {
        float[] hunger = {50f, 50f};
        float[] target = {90f, 90f};
        MealShare.Food pocket = new MealShare.Food(0, 20f, false, false, 1, null);
        MealShare.Food storage = shared(40f, 10);
        List<MealShare.Serving> served = MealShare.serve(hunger, target, new int[] {1, 1},
                List.of(storage, pocket), FILLING);
        // Eater 0 eats its pocket food first although storage has more filling food.
        assertEquals(pocket, served.stream().filter(s -> s.eater() == 0).findFirst().orElseThrow().food());
        assertEquals(0, pocket.count);
        // Eater 1 never takes another's pocket food.
        assertTrue(served.stream().noneMatch(s -> s.eater() == 1 && s.food() == pocket));
    }

    @Test
    void fancyFoodIsRationed() {
        float[] hunger = {0f, 0f};
        float[] target = {90f, 90f};
        MealShare.Food pie = new MealShare.Food(MealShare.SHARED, 64f, true, false, 5, null);
        MealShare.Food bread = shared(40f, 10);
        int[] rationedLeft = {MealShare.RATIONED_PER_DAY, MealShare.RATIONED_PER_DAY};
        MealShare.serve(hunger, target, rationedLeft, List.of(pie, bread), FILLING);
        // One pie each, the rest bread.
        assertEquals(3, pie.count);
        assertEquals(0, rationedLeft[0]);
        assertEquals(0, rationedLeft[1]);
    }

    @Test
    void skipsWastefulServing() {
        // At 70, a 64 serving would waste 34 (more than half of it): the 20 one fits.
        float[] hunger = {70f};
        float[] target = {90f};
        MealShare.Food big = shared(64f, 5);
        MealShare.Food small = shared(20f, 5);
        List<MealShare.Serving> served = MealShare.serve(hunger, target, new int[] {1}, List.of(big, small),
                FILLING);
        assertEquals(1, served.size());
        assertEquals(small, served.get(0).food());
    }

    @Test
    void mustEatSomethingWhenNothingFits() {
        // Only the big serving: an empty plate takes it anyway, once.
        float[] hunger = {70f};
        float[] target = {90f};
        MealShare.Food big = shared(64f, 5);
        List<MealShare.Serving> served = MealShare.serve(hunger, target, new int[] {1}, List.of(big), FILLING);
        assertEquals(1, served.size());
        assertEquals(100f, hunger[0], 0.001f);
    }

    @Test
    void secondHelpingKeepsThePlate() {
        // A villager that already ate this meal does not take an overfilling serving.
        float[] hunger = {70f};
        float[] target = {90f};
        int[] plate = {1};
        List<MealShare.Serving> served = MealShare.serve(hunger, target, new int[] {1}, plate,
                List.of(shared(64f, 5)), FILLING);
        assertTrue(served.isEmpty());
    }
}
