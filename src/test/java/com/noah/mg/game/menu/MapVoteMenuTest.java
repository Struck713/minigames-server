package com.noah.mg.game.menu;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapVoteMenuTest {

    @ParameterizedTest
    @CsvSource({"0, 9", "9, 9", "10, 18", "27, 27", "28, 36", "55, 36"})
    void growsByRowsAndThenByOneRowForThePageButtons(int mapCount, int expectedSize) {
        assertEquals(expectedSize, MapVoteMenu.sizeForMaps(mapCount));
    }

}
