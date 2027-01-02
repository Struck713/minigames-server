package com.noah.mg.menu;

import java.util.List;

/** One screenful of a list that is longer than a menu. */
public record Page<T>(int number, List<T> entries, boolean hasPrevious, boolean hasNext) {

    /** @param number the wanted page, counted from 0. The nearest page that exists is returned. */
    public static <T> Page<T> of(List<T> all, int number, int size) {
        int last = Math.max(0, (all.size() - 1) / size);
        int page = Math.max(0, Math.min(number, last));
        int start = page * size;
        List<T> entries = all.subList(start, Math.min(start + size, all.size()));
        return new Page<>(page, entries, page > 0, page < last);
    }

}
