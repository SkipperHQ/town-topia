package com.alex.test.village.villagers.builder.blueprint;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Minecraft-free blueprint helpers; not run by default (see the change note). */
class BlueprintHelpersTest {

    // =========================================================================
    // PackedLongs
    // =========================================================================

    @Test
    void bitsNeverBelowTwo() {
        assertEquals(2, PackedLongs.bitsFor(1));
        assertEquals(2, PackedLongs.bitsFor(4));
        assertEquals(3, PackedLongs.bitsFor(5));
        assertEquals(5, PackedLongs.bitsFor(17));
    }

    @Test
    void entriesThatSpanTwoLongsComeBack() {
        int bits = 5; // 64 is not a multiple of 5, so some entries cross a long.
        int[] values = new int[40];
        for (int i = 0; i < values.length; i++) {
            values[i] = (i * 7) % 32;
        }
        assertArrayEquals(values, PackedLongs.unpack(PackedLongs.pack(values, bits), bits, values.length));
    }

    @Test
    void shortArrayIsDamage() {
        assertThrows(IllegalArgumentException.class, () -> PackedLongs.unpack(new long[1], 5, 40));
    }

    // =========================================================================
    // VarInts
    // =========================================================================

    @Test
    void varintsRoundTrip() {
        int[] values = {0, 1, 127, 128, 300, 4095, 70000};
        assertArrayEquals(values, VarInts.decode(VarInts.encode(values), values.length));
    }

    @Test
    void truncatedVarintIsDamage() {
        assertThrows(IllegalArgumentException.class, () -> VarInts.decode(new byte[]{(byte) 0x80}, 1));
        assertThrows(IllegalArgumentException.class, () -> VarInts.decode(new byte[]{1}, 2));
    }

    // =========================================================================
    // BlockStateStrings
    // =========================================================================

    @Test
    void parsesNameAndProperties() {
        BlockStateStrings.Parsed p = BlockStateStrings.parse("minecraft:oak_stairs[facing=north,half=bottom]");
        assertEquals("minecraft:oak_stairs", p.name());
        assertEquals(Map.of("facing", "north", "half", "bottom"), p.properties());
        assertEquals("minecraft:oak_stairs[facing=north,half=bottom]",
                BlockStateStrings.format(p.name(), p.properties()));
    }

    @Test
    void forgivesBadText() {
        assertEquals("minecraft:stone", BlockStateStrings.parse(" minecraft:stone ").name());
        assertTrue(BlockStateStrings.parse("minecraft:stone").properties().isEmpty());
        assertEquals(Map.of("a", "b"), BlockStateStrings.parse("x:y[a=b,junk").properties());
        assertNull(BlockStateStrings.parse("  "));
        assertNull(BlockStateStrings.parse("[a=b]"));
    }

    // =========================================================================
    // BlueprintTransform
    // =========================================================================

    @Test
    void clockwiseTurnMovesTheCornerLikeVanilla() {
        // 3 wide (X), 2 long (Z). Vanilla clockwise: (x, z) -> (-z, x), then shifted to 0.
        BlueprintTransform t = new BlueprintTransform(3, 2, BlueprintTransform.MIRROR_NONE, 1);
        assertEquals(2, t.newSizeX());
        assertEquals(3, t.newSizeZ());
        assertEquals(1, t.mapX(0, 0));
        assertEquals(0, t.mapZ(0, 0));
        assertEquals(0, t.mapX(2, 1));
        assertEquals(2, t.mapZ(2, 1));
    }

    @Test
    void everyTransformIsAOneToOneMap() {
        for (int mirror = 0; mirror <= 2; mirror++) {
            for (int turns = 0; turns < 4; turns++) {
                BlueprintTransform t = new BlueprintTransform(4, 3, mirror, turns);
                Set<Integer> seen = new HashSet<>();
                for (int x = 0; x < 4; x++) {
                    for (int z = 0; z < 3; z++) {
                        int nx = t.mapX(x, z), nz = t.mapZ(x, z);
                        assertTrue(nx >= 0 && nx < t.newSizeX() && nz >= 0 && nz < t.newSizeZ());
                        assertTrue(seen.add(nz * t.newSizeX() + nx));
                    }
                }
            }
        }
    }

    @Test
    void mirrorsFlipTheRightAxis() {
        BlueprintTransform lr = new BlueprintTransform(4, 3, BlueprintTransform.MIRROR_LEFT_RIGHT, 0);
        assertEquals(1, lr.mapX(1, 0));
        assertEquals(2, lr.mapZ(1, 0));
        BlueprintTransform fb = new BlueprintTransform(4, 3, BlueprintTransform.MIRROR_FRONT_BACK, 0);
        assertEquals(2, fb.mapX(1, 0));
        assertEquals(0, fb.mapZ(1, 0));
    }

    @Test
    void fourClockwiseTurnsAreNoTurn() {
        BlueprintTransform t = new BlueprintTransform(5, 2, BlueprintTransform.MIRROR_NONE, 4);
        assertEquals(3, t.mapX(3, 1));
        assertEquals(1, t.mapZ(3, 1));
    }
}
