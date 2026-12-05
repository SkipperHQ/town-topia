package com.alex.test.village.nav;

import com.alex.test.village.nav.ToyWorld.Tile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CellGrouperTest {

    private static final long NOW = 1_000_000L;
    private static final int Y = 64;

    private static List<Piece<Tile>> group(ToyWorld w, Tile inCell, long now) {
        long key = ToyWorld.cellKeyOf(inCell);
        return CellGrouper.group(key, w.tilesIn(key), w.adapter, now);
    }

    private static Piece.Link<Tile> onlyLink(Piece<Tile> piece) {
        assertEquals(1, piece.links.size(), "links of " + piece);
        return piece.links.get(0);
    }

    @Test
    void flatFloorIsOnePiece() {
        ToyWorld w = new ToyWorld();
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) w.add(x, Y, z);
        }
        for (Tile t : w.tiles) {
            Tile east = w.at(t.x + 1, Y, t.z);
            Tile south = w.at(t.x, Y, t.z + 1);
            if (east != null) ToyWorld.link(t, east);
            if (south != null) ToyWorld.link(t, south);
        }
        List<Piece<Tile>> pieces = group(w, w.tiles.get(0), NOW);
        assertEquals(1, pieces.size());
        assertEquals(9, pieces.get(0).members.size());
        assertTrue(pieces.get(0).links.isEmpty());
        for (Tile t : w.tiles) assertSame(pieces.get(0), t.piece);
    }

    @Test
    void sealedDoorSplitsIntoTwoPieces() {
        ToyWorld w = new ToyWorld();
        Tile[] left = {w.add(0, Y, 0), w.add(1, Y, 0), w.add(0, Y, 1), w.add(1, Y, 1)};
        Tile[] right = {w.add(3, Y, 0), w.add(4, Y, 0), w.add(3, Y, 1), w.add(4, Y, 1)};
        square(left);
        square(right);
        // The door: one step between the two rooms.
        ToyWorld.link(left[1], right[0]);
        assertEquals(1, group(w, left[0], NOW).size());

        ToyWorld.unlink(left[1], right[0]);
        List<Piece<Tile>> pieces = group(w, left[0], NOW);
        assertEquals(2, pieces.size());
        assertNotSame(left[0].piece, right[0].piece);
        for (Tile t : left) assertSame(left[0].piece, t.piece);
        for (Tile t : right) assertSame(right[0].piece, t.piece);
    }

    @Test
    void chestTopLeavesButIsNotEntered() {
        ToyWorld w = new ToyWorld();
        Tile floor = w.add(0, Y, 0);
        Tile chest = w.add(1, Y, 0, false);
        ToyWorld.link(floor, chest);
        List<Piece<Tile>> pieces = group(w, floor, NOW);
        assertEquals(2, pieces.size());
        assertNotSame(floor.piece, chest.piece);
        Piece.Link<Tile> off = onlyLink(floor.piece);
        assertSame(chest, off.to());
        assertEquals(EdgeKind.ENTER_OFF, off.kind());
        Piece.Link<Tile> down = onlyLink(chest.piece);
        assertSame(floor, down.to());
        assertEquals(EdgeKind.ORDINARY, down.kind());
    }

    @Test
    void slabDropIsOneWay() {
        ToyWorld w = new ToyWorld();
        Tile a = w.add(0, Y, 0);
        Tile b = w.add(1, Y, 0);
        ToyWorld.dropInto(a, b);
        List<Piece<Tile>> pieces = group(w, a, NOW);
        assertEquals(2, pieces.size());
        Piece.Link<Tile> drop = onlyLink(a.piece);
        assertSame(b, drop.to());
        assertEquals(EdgeKind.ORDINARY, drop.kind());
        assertTrue(b.piece.links.isEmpty());
    }

    @Test
    void failedJumpSplitsAPiece() {
        ToyWorld w = new ToyWorld();
        Tile a = w.add(0, Y, 0);
        Tile b = w.add(1, Y, 0);
        Tile c = w.add(2, Y, 0);
        ToyWorld.link(a, b);
        ToyWorld.link(b, c);
        ToyWorld.fail(b, c, NOW + 1000);

        List<Piece<Tile>> pieces = group(w, a, NOW);
        assertEquals(2, pieces.size());
        assertSame(a.piece, b.piece);
        assertNotSame(b.piece, c.piece);
        assertEquals(1, c.piece.members.size());
        Piece.Link<Tile> out = onlyLink(b.piece);
        assertSame(c, out.to());
        assertEquals(EdgeKind.FAILED, out.kind());
        Piece.Link<Tile> back = onlyLink(c.piece);
        assertSame(b, back.to());
        assertEquals(EdgeKind.ORDINARY, back.kind());

        assertEquals(1, group(w, a, NOW + 2000).size());
        assertSame(a.piece, c.piece);
    }

    @Test
    void linksAcrossCellsAreKept() {
        ToyWorld w = new ToyWorld();
        Tile a = w.add(15, Y, 0);
        Tile b = w.add(16, Y, 0);
        ToyWorld.link(a, b);
        List<Piece<Tile>> pieces = CellGrouper.group(ToyWorld.cellKeyOf(a), List.of(a), w.adapter, NOW);
        assertEquals(1, pieces.size());
        assertEquals(List.of(a), pieces.get(0).members);
        Piece.Link<Tile> across = onlyLink(pieces.get(0));
        assertSame(b, across.to());
        assertEquals(EdgeKind.ORDINARY, across.kind());
    }

    @Test
    void lowestKindWinsPerTarget() {
        ToyWorld w = new ToyWorld();
        Tile a1 = w.add(15, Y, 0);
        Tile a2 = w.add(15, Y, 1);
        Tile b = w.add(16, Y, 0);
        ToyWorld.link(a1, a2);
        ToyWorld.link(a1, b);
        ToyWorld.link(a2, b);
        ToyWorld.fail(a1, b, NOW + 1000);
        List<Piece<Tile>> pieces = group(w, a1, NOW);
        assertEquals(1, pieces.size());
        Piece.Link<Tile> toB = onlyLink(pieces.get(0));
        assertSame(b, toB.to());
        assertEquals(EdgeKind.ORDINARY, toB.kind());
    }

    private static void square(Tile[] room) {
        ToyWorld.link(room[0], room[1]);
        ToyWorld.link(room[0], room[2]);
        ToyWorld.link(room[1], room[3]);
        ToyWorld.link(room[2], room[3]);
    }
}
