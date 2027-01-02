package com.noah.mg.menu;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuTest {

    @ParameterizedTest
    @CsvSource({"0, 9", "1, 9", "9, 9", "10, 18", "54, 54", "55, 54"})
    void sizeIsWholeRowsWithinWhatAnInventoryAllows(int buttonCount, int expectedSize) {
        assertEquals(expectedSize, Menu.sizeFor(buttonCount));
    }

}
