package com.noah.mg.game.mode.hungergames;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChestLootTest {

    private static final List<Integer> EMPTY_CHEST = IntStream.range(0, 27).boxed().toList();

    @Test
    void putsBetweenThreeAndSixItemsInAChest() {
        Random random = new Random(1);
        Set<Integer> counts = new HashSet<>();
        for (int i = 0; i < 1000; i++) counts.add(ChestLoot.rollItemCount(random));

        assertEquals(Set.of(3, 4, 5, 6), counts);
    }

    @Test
    void picksDistinctSlots() {
        List<Integer> slots = ChestLoot.pickSlots(EMPTY_CHEST, 6, new Random(1));

        assertEquals(6, new HashSet<>(slots).size());
    }

    @Test
    void canPickEverySlotIncludingTheLast() {
        List<Integer> slots = ChestLoot.pickSlots(EMPTY_CHEST, 27, new Random(1));

        assertEquals(new HashSet<>(EMPTY_CHEST), new HashSet<>(slots));
    }

    @Test
    void onlyPicksFromTheFreeSlots() {
        List<Integer> slots = ChestLoot.pickSlots(List.of(4, 9), 6, new Random(1));

        assertEquals(Set.of(4, 9), new HashSet<>(slots));
    }

    @Test
    void picksNothingWhenTheChestIsFull() {
        assertTrue(ChestLoot.pickSlots(List.of(), 3, new Random(1)).isEmpty());
    }

}
