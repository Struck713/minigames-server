package com.noah.mg.game;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ForceResultTest {

    @ParameterizedTest
    @CsvSource({
            "false, 2, 2, true,  FORCED",
            "false, 5, 2, true,  FORCED",
            "false, 1, 1, true,  FORCED",
            "true,  5, 2, true,  ALREADY_FORCED",
            "false, 1, 2, true,  NOT_ENOUGH_PLAYERS",
            "false, 0, 1, true,  NOT_ENOUGH_PLAYERS",
            "false, 5, 2, false, NO_MAPS",
    })
    void onlyForcesAStartThatCanHappen(boolean alreadyForced, int playerCount, int minimumPlayers, boolean hasMaps, ForceResult expected) {
        assertEquals(expected, ForceResult.of(alreadyForced, playerCount, minimumPlayers, hasMaps));
    }

}
