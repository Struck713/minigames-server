package com.noah.mg.menu;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuPageTest {

    @Test
    void emptyListIsOneEmptyPage() {
        MenuPage page = MenuPage.of(0, 27, 0);
        assertEquals(new MenuPage(0, 1, 0, 0), page);
        assertFalse(page.hasPrevious());
        assertFalse(page.hasNext());
    }

    @Test
    void fullPageHasNoSecondPage() {
        MenuPage page = MenuPage.of(27, 27, 0);
        assertEquals(new MenuPage(0, 1, 0, 27), page);
        assertFalse(page.hasNext());
    }

    @Test
    void extraItemsGoToTheNextPage() {
        MenuPage first = MenuPage.of(28, 27, 0);
        MenuPage second = MenuPage.of(28, 27, 1);

        assertEquals(new MenuPage(0, 2, 0, 27), first);
        assertTrue(first.hasNext());
        assertEquals(new MenuPage(1, 2, 27, 28), second);
        assertTrue(second.hasPrevious());
        assertFalse(second.hasNext());
    }

    @Test
    void outOfRangePageNumberGivesTheNearestPage() {
        assertEquals(1, MenuPage.of(28, 27, 5).number());
        assertEquals(0, MenuPage.of(28, 27, -1).number());
    }

}
