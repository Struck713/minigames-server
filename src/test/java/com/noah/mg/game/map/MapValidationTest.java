package com.noah.mg.game.map;

import com.noah.mg.Hub;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapValidationTest {

    private static final java.util.Map<String, Integer> REQUIRED = java.util.Map.of("spawns", 2, "zombie", 1);
    private static final String POINT = "{ \"x\": 0.5, \"y\": 65, \"z\": 0.5 }";

    private static MapInformation information(String json) {
        return Hub.GSON.fromJson(json, MapInformation.class);
    }

    private static Map data(String json) {
        return Hub.GSON.fromJson(json, Map.class);
    }

    private static final MapInformation NAMED = information("{ \"name\": \"Castle\", \"description\": \"A castle.\" }");

    @Test
    void acceptsAMapWithEnoughOfEveryGroup() {
        Map map = data("{ \"points\": { \"spawns\": [" + POINT + "," + POINT + "], \"zombie\": [" + POINT + "] } }");

        assertEquals(List.of(), MapValidation.problems(NAMED, map, REQUIRED));
    }

    @Test
    void listsEveryGroupThatIsShort() {
        Map map = data("{ \"points\": { \"spawns\": [" + POINT + "] } }");

        assertEquals(List.of(
                "data.json needs at least 2 points in \"spawns\" but has 1",
                "data.json needs at least 1 points in \"zombie\" but has 0"
        ), MapValidation.problems(NAMED, map, REQUIRED));
    }

    @Test
    void rejectsDataWithoutPoints() {
        assertEquals(2, MapValidation.problems(NAMED, data("{}"), REQUIRED).size());
    }

    @Test
    void rejectsAnEmptyPointEntry() {
        Map map = data("{ \"points\": { \"spawns\": [" + POINT + ", null] } }");

        assertEquals(List.of("data.json has an empty entry in \"spawns\""),
                MapValidation.problems(NAMED, map, java.util.Map.of("spawns", 1)));
    }

    @Test
    void needsANameAndADescription() {
        assertEquals(List.of("config.json has no name", "config.json has no description"),
                MapValidation.problems(information("{ \"description\": \" \" }"), data("{}"), java.util.Map.of()));
    }

}
