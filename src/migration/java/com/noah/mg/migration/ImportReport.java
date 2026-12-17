package com.noah.mg.migration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Per-collection counts and the details behind them. */
public final class ImportReport {

    /** Counts for one source collection. */
    public static final class Counts {
        public int source;
        public int imported;
        public int merged;
        public int rejected;
    }

    private final Map<String, Counts> counts = new LinkedHashMap<>();
    private final List<String> merges = new ArrayList<>();
    private final List<String> notes = new ArrayList<>();
    private final List<String> rejections = new ArrayList<>();

    Counts of(String collection) {
        return counts.computeIfAbsent(collection, name -> new Counts());
    }

    void merge(String collection, String detail) {
        of(collection).merged++;
        merges.add(collection + ": " + detail);
    }

    /** Something the reader should mention without counting as a merge. */
    void note(String detail) {
        notes.add(detail);
    }

    void reject(String collection, String detail) {
        of(collection).rejected++;
        rejections.add(collection + ": " + detail);
    }

    boolean hasRejections() {
        return !rejections.isEmpty();
    }

    public List<String> rejections() {
        return List.copyOf(rejections);
    }

    public String render() {
        StringBuilder out = new StringBuilder();
        out.append(String.format("%-20s %8s %10s %8s %9s%n", "collection", "source", "imported", "merged", "rejected"));
        counts.forEach((name, c) -> out.append(String.format("%-20s %8d %10d %8d %9d%n",
                name, c.source, c.imported, c.merged, c.rejected)));
        if (!merges.isEmpty()) {
            out.append("\nMerged or dropped:\n");
            merges.forEach(m -> out.append("  ").append(m).append('\n'));
        }
        if (!notes.isEmpty()) {
            out.append("\nNotes:\n");
            notes.forEach(n -> out.append("  ").append(n).append('\n'));
        }
        if (!rejections.isEmpty()) {
            out.append("\nRejected (nothing was written):\n");
            rejections.forEach(r -> out.append("  ").append(r).append('\n'));
        }
        return out.toString();
    }

}
