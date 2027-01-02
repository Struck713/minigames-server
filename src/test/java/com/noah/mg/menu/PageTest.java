package com.noah.mg.menu;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageTest {

    private static final List<Integer> SIXTY = IntStream.range(0, 60).boxed().toList();

    @Test
    void splitsEntriesIntoPages() {
        Page<Integer> first = Page.of(SIXTY, 0, 27);
        assertEquals(SIXTY.subList(0, 27), first.entries());
        assertFalse(first.hasPrevious());
        assertTrue(first.hasNext());

        Page<Integer> last = Page.of(SIXTY, 2, 27);
        assertEquals(SIXTY.subList(54, 60), last.entries());
        assertTrue(last.hasPrevious());
        assertFalse(last.hasNext());
    }

    @Test
    void movesBackWhenThePageNoLongerExists() {
        Page<Integer> page = Page.of(SIXTY.subList(0, 27), 1, 27);

        assertEquals(0, page.number());
        assertEquals(27, page.entries().size());
    }

    @Test
    void hasOneEmptyPageWhenThereIsNothingToShow() {
        Page<Integer> page = Page.of(List.<Integer>of(), 0, 27);

        assertEquals(0, page.number());
        assertTrue(page.entries().isEmpty());
        assertFalse(page.hasNext());
    }

    @Test
    void hasNoSecondPageWhenTheFirstIsExactlyFull() {
        assertFalse(Page.of(SIXTY.subList(0, 27), 0, 27).hasNext());
        assertTrue(Page.of(SIXTY.subList(0, 28), 0, 27).hasNext());
    }

    @Test
    void negativePageNumberGivesTheFirstPage() {
        assertEquals(0, Page.of(SIXTY, -1, 27).number());
    }

}
