package com.noah.mg.game.menu;

import java.util.List;

/** Fits items into a chest inventory, adding a row for page buttons once they no longer fit. */
public record PageLayout(int itemCount) {

    public static final int ROW_SIZE = 9;
    public static final int ITEMS_PER_PAGE = 3 * ROW_SIZE;

    public int pageCount() {
        return Math.max(1, Math.ceilDiv(this.itemCount, ITEMS_PER_PAGE));
    }

    public int inventorySize() {
        if (this.pageCount() > 1) return ITEMS_PER_PAGE + ROW_SIZE;
        return Math.max(1, Math.ceilDiv(this.itemCount, ROW_SIZE)) * ROW_SIZE;
    }

    public <T> List<T> itemsOn(List<T> items, int page) {
        int start = page * ITEMS_PER_PAGE;
        return items.subList(start, Math.min(start + ITEMS_PER_PAGE, items.size()));
    }

}
