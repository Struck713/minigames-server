package com.noah.mg.game.games.blockhunt;

import com.noah.mg.Hub;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BlockHuntMapTest {

    private static final String ONLY_SPAWNS = "{ \"points\": { \"spawns\": [ { \"x\": 0.5, \"y\": 65, \"z\": 0.5 } ] } }";

    @Test
    void readsTheDataEveryMapHas() {
        BlockHuntMap map = Hub.GSON.fromJson(ONLY_SPAWNS, BlockHuntMap.class);

        assertEquals(1, map.getPoints().size());
        assertEquals(65, map.getPoints().get(0).getY());
    }

    @Test
    void fallsBackToTheDefaultDisguisesIfTheMapListsNone() {
        BlockHuntMap map = Hub.GSON.fromJson(ONLY_SPAWNS, BlockHuntMap.class);

        assertEquals(BlockHuntMap.DEFAULT_DISGUISES, map.getDisguises());
    }

}
