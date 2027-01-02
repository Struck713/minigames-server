package com.noah.mg.database;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Runs database work off the main thread, one task at a time in the order it was handed over,
 * so a read always sees the writes submitted before it.
 * <p>
 * Tasks must not touch the Bukkit API, and must be given copies of anything the main thread can change.
 */
public class DatabaseExecutor {

    private static final long SHUTDOWN_SECONDS = 30;

    private final ExecutorService queue = Executors.newSingleThreadExecutor(task -> new Thread(task, "minigames-database"));
    private final Executor mainThread;
    private final Logger logger;

    public DatabaseExecutor(Executor mainThread, Logger logger) {
        this.mainThread = mainThread;
        this.logger = logger;
    }

    /** For a caller that is already off the main thread and waits for the result. */
    public <T> CompletableFuture<T> submit(Supplier<T> work) {
        return CompletableFuture.supplyAsync(work, this.queue);
    }

    /** @param description completes "Could not ..." in the log if the task fails. */
    public void write(String description, Runnable work) {
        this.queue.execute(() -> {
            try {
                work.run();
            } catch (RuntimeException e) {
                this.log(description, e);
            }
        });
    }

    /** Runs {@code work} in the queue, then exactly one of the callbacks on the main thread. */
    public <T> void call(String description, Supplier<T> work, Consumer<T> success, Consumer<RuntimeException> failure) {
        this.queue.execute(() -> {
            T result;
            try {
                result = work.get();
            } catch (RuntimeException e) {
                this.log(description, e);
                this.mainThread.execute(() -> failure.accept(e));
                return;
            }
            this.mainThread.execute(() -> success.accept(result));
        });
    }

    /** Stops taking work and waits for what is queued. Call before the data store closes. */
    public void shutdown() {
        this.queue.shutdown();
        try {
            if (this.queue.awaitTermination(SHUTDOWN_SECONDS, TimeUnit.SECONDS)) return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        List<Runnable> dropped = this.queue.shutdownNow();
        this.logger.severe("Gave up waiting for the database; " + dropped.size() + " queued tasks were not run.");
    }

    private void log(String description, RuntimeException e) {
        this.logger.log(Level.SEVERE, "Could not " + description, e);
    }

}
