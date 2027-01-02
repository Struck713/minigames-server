package com.noah.mg.game;

import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Background work of which only the latest request matters, such as copying one lobby's map.
 * {@code start} and {@code cancel} belong to the main thread.
 *
 * <p>The background executor must run one task at a time, in order. That keeps two pieces of work
 * off the same files, and runs a cancelled one's clean up before whatever is started next.
 */
public class LatestTask {

    private final Executor background;
    private final Executor mainThread;

    private volatile int latestRequest;
    private boolean isPending;

    public LatestTask(Executor background, Executor mainThread) {
        this.background = background;
        this.mainThread = mainThread;
    }

    public <T> void start(Callable<T> work, Consumer<T> onDone, Consumer<Exception> onFailure) {
        int request = ++this.latestRequest;
        this.isPending = true;
        this.background.execute(() -> {
            if (request != this.latestRequest) return;
            try {
                T result = work.call();
                this.handOver(request, () -> onDone.accept(result));
            } catch (Exception e) {
                this.handOver(request, () -> onFailure.accept(e));
            }
        });
    }

    /** Drops work whose result has not been handed over yet, then cleans up after it. */
    public void cancel(Runnable cleanUp) {
        if (!this.isPending) return;
        this.latestRequest++;
        this.isPending = false;
        this.background.execute(cleanUp);
    }

    private void handOver(int request, Runnable result) {
        this.mainThread.execute(() -> {
            if (request != this.latestRequest) return;
            this.isPending = false;
            result.run();
        });
    }

}
