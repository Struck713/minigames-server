package com.noah.mg.game.map;

import com.noah.mg.Hub;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapTest {

    private static final List<MapPoint> SPAWNS = List.of(
            new MapPoint(0, 65, -10), new MapPoint(10, 65, 0), new MapPoint(0, 65, 10), new MapPoint(-10, 65, 0));

    private static Map arena(List<MapPoint> spawns) {
        Map map = new Map();
        spawns.forEach(spawn -> map.addPoint("spawns", spawn));
        MapInformation information = new MapInformation();
        information.setName("Arena");
        map.setInformation(information);
        return map;
    }

    @Test
    void givesEveryPlayerTheirOwnSpawnWhileThereAreEnough() {
        List<MapPoint> assigned = arena(SPAWNS).assignSpawns(3, new Random(1));

        assertEquals(3, assigned.size());
        assertEquals(3, new HashSet<>(assigned).size());
    }

    @Test
    void reusesSpawnsEvenlyWhenTheyRunOut() {
        List<MapPoint> assigned = arena(SPAWNS).assignSpawns(10, new Random(1));

        assertEquals(10, assigned.size());
        for (MapPoint spawn : SPAWNS) {
            int uses = Collections.frequency(assigned, spawn);
            assertTrue(uses == 2 || uses == 3, spawn + " used " + uses + " times");
        }
    }

    @Test
    void shufflesTheSpawns() {
        Random random = new Random(1);
        HashSet<MapPoint> firstSpawns = new HashSet<>();
        for (int i = 0; i < 100; i++) firstSpawns.add(arena(SPAWNS).assignSpawns(1, random).get(0));

        assertEquals(new HashSet<>(SPAWNS), firstSpawns);
    }

    @Test
    void namesTheMapWhenItHasNoSpawns() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> arena(List.of()).assignSpawns(2, new Random(1)));

        assertTrue(exception.getMessage().contains("Arena"));
    }

    @Test
    void treatsAnEmptySpawnListLikeAMissingOne() {
        Map map = Hub.GSON.fromJson("{ \"points\": { \"spawns\": [] } }", Map.class);
        map.setInformation(new MapInformation());

        assertThrows(IllegalStateException.class, () -> map.assignSpawns(2, new Random(1)));
    }

}
