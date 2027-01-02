package com.noah.mg.game;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpawnAssignmentTest {

    private static final List<String> SPAWNS = List.of("north", "east", "south", "west");

    @Test
    void givesEveryPlayerTheirOwnSpawnWhileThereAreEnough() {
        List<String> assigned = SpawnAssignment.assign(SPAWNS, 3, new Random(1), "Arena");

        assertEquals(3, assigned.size());
        assertEquals(3, new HashSet<>(assigned).size());
    }

    @Test
    void reusesSpawnsEvenlyWhenTheyRunOut() {
        List<String> assigned = SpawnAssignment.assign(SPAWNS, 10, new Random(1), "Arena");

        assertEquals(10, assigned.size());
        for (String spawn : SPAWNS) {
            int uses = Collections.frequency(assigned, spawn);
            assertTrue(uses == 2 || uses == 3, spawn + " used " + uses + " times");
        }
    }

    @Test
    void shufflesTheSpawns() {
        Random random = new Random(1);
        HashSet<String> firstSpawns = new HashSet<>();
        for (int i = 0; i < 100; i++) firstSpawns.add(SpawnAssignment.assign(SPAWNS, 1, random, "Arena").get(0));

        assertEquals(new HashSet<>(SPAWNS), firstSpawns);
    }

    @Test
    void namesTheMapWhenItHasNoSpawns() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> SpawnAssignment.assign(List.of(), 2, new Random(1), "Arena"));

        assertTrue(exception.getMessage().contains("Arena"));
    }

    @Test
    void treatsAMissingSpawnListAsEmpty() {
        assertThrows(IllegalStateException.class,
                () -> SpawnAssignment.assign(null, 2, new Random(1), "Arena"));
    }

}
