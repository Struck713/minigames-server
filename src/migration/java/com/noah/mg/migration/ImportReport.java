package com.noah.mg.migration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Per-collection counts and the details behind them. Immutable: each step returns its own, joined with {@link #plus}. */
public final class ImportReport {

    /** Counts for one source collection. */
    public record Counts(int source, int imported, int merged, int rejected) {

        Counts plus(Counts other) {
            return new Counts(this.source + other.source, this.imported + other.imported,
                    this.merged + other.merged, this.rejected + other.rejected);
        }

    }

    /** Collects one step's entries. Keep it inside the step that creates it and return {@link #build()}. */
    static final class Builder {

        private final Map<String, Counts> counts = new LinkedHashMap<>();
        private final List<String> merges = new ArrayList<>();
        private final List<String> notes = new ArrayList<>();
        private final List<String> rejections = new ArrayList<>();

        private void count(String collection, Counts counts) {
            this.counts.merge(collection, counts, Counts::plus);
        }

        void source(String collection, int amount) {
            count(collection, new Counts(amount, 0, 0, 0));
        }

        void imported(String collection, int amount) {
            count(collection, new Counts(0, amount, 0, 0));
        }

        void merge(String collection, String detail) {
            count(collection, new Counts(0, 0, 1, 0));
            this.merges.add(collection + ": " + detail);
        }

        /** Something the report should mention without counting as a merge. */
        void note(String detail) {
            this.notes.add(detail);
        }

        void reject(String collection, String detail) {
            count(collection, new Counts(0, 0, 0, 1));
            this.rejections.add(collection + ": " + detail);
        }

        ImportReport build() {
            return new ImportReport(this.counts, this.merges, this.notes, this.rejections);
        }

    }

    static final ImportReport EMPTY = new Builder().build();

    private final Map<String, Counts> counts;
    private final List<String> merges;
    private final List<String> notes;
    private final List<String> rejections;

    private ImportReport(Map<String, Counts> counts, List<String> merges, List<String> notes, List<String> rejections) {
        this.counts = Collections.unmodifiableMap(new LinkedHashMap<>(counts));
        this.merges = List.copyOf(merges);
        this.notes = List.copyOf(notes);
        this.rejections = List.copyOf(rejections);
    }

    /** A new report holding this one's entries followed by the other's. */
    ImportReport plus(ImportReport other) {
        Map<String, Counts> counts = new LinkedHashMap<>(this.counts);
        other.counts.forEach((collection, added) -> counts.merge(collection, added, Counts::plus));
        return new ImportReport(counts, concat(this.merges, other.merges),
                concat(this.notes, other.notes), concat(this.rejections, other.rejections));
    }

    private static List<String> concat(List<String> first, List<String> second) {
        return Stream.concat(first.stream(), second.stream()).toList();
    }

    boolean hasRejections() {
        return !rejections.isEmpty();
    }

    public List<String> rejections() {
        return rejections;
    }

    public String render() {
        StringBuilder out = new StringBuilder();
        out.append(String.format("%-20s %8s %10s %8s %9s%n", "collection", "source", "imported", "merged", "rejected"));
        counts.forEach((name, c) -> out.append(String.format("%-20s %8d %10d %8d %9d%n",
                name, c.source(), c.imported(), c.merged(), c.rejected())));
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
