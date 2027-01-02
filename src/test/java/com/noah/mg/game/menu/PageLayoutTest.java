package com.noah.mg.game.menu;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageLayoutTest {

    @ParameterizedTest
    @CsvSource({"0, 1, 9", "9, 1, 9", "10, 1, 18", "27, 1, 27", "28, 2, 36", "55, 3, 36"})
    void growsByRowsAndThenByPages(int itemCount, int expectedPages, int expectedSize) {
        PageLayout layout = new PageLayout(itemCount);

        assertEquals(expectedPages, layout.pageCount());
        assertEquals(expectedSize, layout.inventorySize());
    }

    @ParameterizedTest
    @CsvSource({"0, 0, 27", "1, 27, 30"})
    void splitsItemsIntoPages(int page, int expectedFirst, int expectedEnd) {
        List<Integer> items = IntStream.range(0, 30).boxed().toList();

        assertEquals(items.subList(expectedFirst, expectedEnd), new PageLayout(items.size()).itemsOn(items, page));
    }

}
