package com.noah.mg.game;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LatestTaskTest {

    private final Queue<Runnable> background = new ArrayDeque<>();
    private final Queue<Runnable> mainThread = new ArrayDeque<>();
    private final List<String> events = new ArrayList<>();
    private final LatestTask task = new LatestTask(this.background::add, this.mainThread::add);

    private static void runAll(Queue<Runnable> queue) {
        while (!queue.isEmpty()) queue.poll().run();
    }

    private void start(String name) {
        this.task.start(() -> {
            this.events.add("copy " + name);
            return name;
        }, result -> this.events.add("ready " + result), failure -> this.events.add("failed " + name));
    }

    private void cancel() {
        this.task.cancel(() -> this.events.add("clean up"));
    }

    @Test
    void handsTheResultToTheMainThread() {
        this.start("castle");
        runAll(this.background);
        assertEquals(List.of("copy castle"), this.events);

        runAll(this.mainThread);

        assertEquals(List.of("copy castle", "ready castle"), this.events);
    }

    @Test
    void reportsAFailure() {
        this.task.start(() -> { throw new IllegalStateException(); }, result -> this.events.add("ready"), failure -> this.events.add("failed"));
        runAll(this.background);
        runAll(this.mainThread);

        assertEquals(List.of("failed"), this.events);
    }

    @Test
    void neverStartsWorkCancelledWhileItWaited() {
        this.start("castle");
        this.cancel();
        runAll(this.background);
        runAll(this.mainThread);

        assertEquals(List.of("clean up"), this.events);
    }

    @Test
    void dropsAResultCancelledAfterTheWorkWasDone() {
        this.start("castle");
        runAll(this.background);
        this.cancel();
        runAll(this.background);
        runAll(this.mainThread);

        assertEquals(List.of("copy castle", "clean up"), this.events);
    }

    @Test
    void cleansUpBeforeTheNextWorkStarts() {
        this.start("castle");
        this.cancel();
        this.start("desert");
        runAll(this.background);
        runAll(this.mainThread);

        assertEquals(List.of("clean up", "copy desert", "ready desert"), this.events);
    }

    @Test
    void hasNothingToCancelOnceTheResultWasHandedOver() {
        this.start("castle");
        runAll(this.background);
        runAll(this.mainThread);

        this.cancel();
        runAll(this.background);

        assertEquals(List.of("copy castle", "ready castle"), this.events);
    }

}
