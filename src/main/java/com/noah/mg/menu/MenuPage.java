package com.noah.mg.menu;

/** One page of a list in a menu. Holds the items from index {@code from} up to, but not including, {@code to}. */
public record MenuPage(int number, int pageCount, int from, int to) {

    /** A page number outside the list gives the nearest page, as a list can shrink while its menu is open. */
    public static MenuPage of(int itemCount, int itemsPerPage, int requestedNumber) {
        int pageCount = Math.max(1, Math.ceilDiv(itemCount, itemsPerPage));
        int number = Math.clamp(requestedNumber, 0, pageCount - 1);
        int from = number * itemsPerPage;
        return new MenuPage(number, pageCount, from, Math.min(from + itemsPerPage, itemCount));
    }

    public boolean hasPrevious() {
        return this.number > 0;
    }

    public boolean hasNext() {
        return this.number < this.pageCount - 1;
    }

}
