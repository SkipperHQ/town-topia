package com.alex.test.village.farawake;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FarHoldBookTest {

    private static final UUID A = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID B = UUID.fromString("00000000-0000-0000-0000-00000000000b");

    /** Records every ticket add: which tick, which chunk. */
    private static final class Fake implements FarHoldBook.Tickets {
        record Add(long tick, long chunk) {}

        final List<Add> adds = new ArrayList<>();
        long now;

        @Override
        public void add(long chunk) {
            adds.add(new Add(now, chunk));
        }

        void tick(FarHoldBook book, long tick) {
            now = tick;
            book.tick(tick, this);
        }

        List<Long> chunksAt(long tick) {
            List<Long> out = new ArrayList<>();
            for (Add add : adds) if (add.tick() == tick) out.add(add.chunk());
            return out;
        }

        List<Long> ticksOf(long chunk) {
            List<Long> out = new ArrayList<>();
            for (Add add : adds) if (add.chunk() == chunk) out.add(add.tick());
            return out;
        }
    }

    private static FarHoldBook book(int newPerTick) {
        return new FarHoldBook(new FarHoldBook.Settings(newPerTick, 100, 1200));
    }

    @Test
    void newHoldsLimitedPerTickBestRankFirst() {
        FarHoldBook book = book(2);
        Fake fake = new Fake();
        for (long c = 1; c <= 10; c++) {
            FarRank rank = c == 7 ? FarRank.HOME : c == 9 ? FarRank.FOOD : FarRank.WORK;
            book.need(c, A, rank, 0);
        }
        fake.tick(book, 0);
        assertEquals(List.of(7L, 9L), fake.chunksAt(0));
        fake.tick(book, 1);
        assertEquals(List.of(1L, 2L), fake.chunksAt(1));
        assertEquals(4, book.heldCount());
        assertEquals(6, book.waitingCount());
    }

    @Test
    void renewsEveryHundredTicksStaggeredByChunk() {
        FarHoldBook book = book(2);
        Fake fake = new Fake();
        book.need(3, A, FarRank.WORK, 0);
        book.need(50, A, FarRank.WORK, 0);
        for (long t = 0; t <= 260; t++) fake.tick(book, t);
        assertEquals(List.of(0L, 97L, 197L), fake.ticksOf(3));
        assertEquals(List.of(0L, 50L, 150L, 250L), fake.ticksOf(50));
    }

    @Test
    void forgetsOnlyAfterReleaseDelay() {
        FarHoldBook book = book(2);
        Fake fake = new Fake();
        book.need(1, A, FarRank.WORK, 0);
        for (long t = 0; t < 1200; t++) fake.tick(book, t);
        assertTrue(book.held(1));
        assertEquals(0, book.forgottenLastTick());
        fake.tick(book, 1200);
        assertFalse(book.held(1));
        assertEquals(1, book.forgottenLastTick());
        int addsSoFar = fake.adds.size();
        for (long t = 1201; t <= 1500; t++) fake.tick(book, t);
        assertEquals(addsSoFar, fake.adds.size());
        assertEquals(0, book.heldCount());
    }

    @Test
    void forgetVillageKeepsChunksAnotherVillageNeeds() {
        FarHoldBook book = book(4);
        Fake fake = new Fake();
        book.need(1, A, FarRank.WORK, 0);
        book.need(1, B, FarRank.WORK, 0);
        book.need(2, A, FarRank.WORK, 0);
        fake.tick(book, 0);
        assertEquals(2, book.heldCount());
        book.forgetVillage(A);
        fake.tick(book, 1);
        assertTrue(book.held(1));
        assertFalse(book.held(2));
        assertEquals(1, book.forgottenLastTick());
        assertEquals(0, book.heldCount(A));
        assertEquals(1, book.heldCount(B));
    }

    @Test
    void forgetAllStopsEveryRenewal() {
        FarHoldBook book = book(2);
        Fake fake = new Fake();
        book.need(1, A, FarRank.WORK, 0);
        book.need(2, B, FarRank.HOME, 0);
        fake.tick(book, 0);
        book.forgetAll();
        for (long t = 1; t <= 300; t++) fake.tick(book, t);
        assertEquals(2, fake.adds.size());
        assertEquals(0, book.heldCount());
        assertFalse(book.held(1));
        assertFalse(book.held(2));
    }

    @Test
    void everyNeededChunkIsHeldInTheEnd() {
        FarHoldBook book = book(4);
        Fake fake = new Fake();
        for (long c = 1; c <= 50; c++) book.need(c, A, FarRank.FREE, 0);
        for (long t = 0; t <= 11; t++) fake.tick(book, t);
        assertEquals(48, book.heldCount());
        assertEquals(2, book.waitingCount());
        fake.tick(book, 12);
        assertEquals(50, book.heldCount());
        assertEquals(0, book.waitingCount());
        assertEquals(2, book.addedLastTick());
    }

    @Test
    void heldCountPerVillage() {
        FarHoldBook book = book(4);
        Fake fake = new Fake();
        book.need(1, A, FarRank.WORK, 0);
        book.need(2, A, FarRank.WORK, 0);
        book.need(2, B, FarRank.WORK, 0);
        book.need(3, B, FarRank.WORK, 0);
        fake.tick(book, 0);
        assertEquals(2, book.heldCount(A));
        assertEquals(2, book.heldCount(B));
        assertEquals(3, book.heldCount());
    }

    @Test
    void bestRankOfTwoVillagesDecidesOrder() {
        FarHoldBook book = book(1);
        Fake fake = new Fake();
        book.need(1, A, FarRank.WORK, 0);
        book.need(5, A, FarRank.FREE, 0);
        book.need(5, B, FarRank.HOME, 0);
        fake.tick(book, 0);
        fake.tick(book, 1);
        assertEquals(List.of(5L), fake.chunksAt(0));
        assertEquals(List.of(1L), fake.chunksAt(1));
    }
}
