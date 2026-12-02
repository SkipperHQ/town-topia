package com.alex.test.village.names;

import net.minecraft.util.RandomSource;

import java.util.Set;

/**
 * Makes a village's first name from two halves ("Ever" + "green" = Evergreen, "Oak" + "vale" = Oakvale), never
 * one another village already has. About 2,500 names; past that a number is added ("Oakvale 2").
 */
final class VillageNameGenerator {

    private static final String[] STARTS = {
            "Ever", "Oak", "Ash", "Elm", "Birch", "Willow", "Pine", "Maple", "Cedar", "Hazel",
            "Stone", "River", "Brook", "Fern", "Moss", "Thorn", "Rose", "Holly", "Heather", "Clover",
            "Green", "Gold", "Silver", "Amber", "Red", "White", "Black", "Grey", "Bright", "Fair",
            "Honey", "Apple", "Barley", "Wheat", "Mill", "Wind", "Sun", "Moon", "Frost", "Rain",
            "Hollow", "Lark", "Wren", "Robin", "Fox", "Hart", "Badger", "Otter", "Bram", "Kings"};

    private static final String[] ENDS = {
            "green", "vale", "ford", "brook", "field", "wood", "dale", "ridge", "hill", "stead",
            "haven", "wick", "ton", "bury", "mere", "moor", "shire", "well", "gate", "fall",
            "crest", "hollow", "meadow", "bridge", "marsh", "glen", "cross", "port", "watch", "holm",
            "thorpe", "by", "worth", "combe", "ley", "minster", "burn", "rock", "shaw", "fen",
            "bank", "end", "leigh", "mouth", "side", "spring", "water", "hurst", "low", "more"};

    private VillageNameGenerator() {}

    /** A name no village has; {@code taken} holds {@link VillageNames#key} of every name in use. */
    static String make(RandomSource random, Set<String> taken) {
        for (int tries = 0; tries < 200; tries++) {
            String start = STARTS[random.nextInt(STARTS.length)];
            String end = ENDS[random.nextInt(ENDS.length)];
            // "Greengreen", "Hollowhollow": a half twice reads badly.
            if (start.equalsIgnoreCase(end)) continue;
            String name = start + end;
            if (!taken.contains(VillageNames.key(name))) return name;
        }
        String base = STARTS[random.nextInt(STARTS.length)] + ENDS[random.nextInt(ENDS.length)];
        for (int number = 2; ; number++) {
            String name = base + " " + number;
            if (!taken.contains(VillageNames.key(name))) return name;
        }
    }
}
