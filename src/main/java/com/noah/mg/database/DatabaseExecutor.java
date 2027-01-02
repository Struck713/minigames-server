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

    private final ExecutorService queue = Executors.newSingleThreadExecutor(this::startThread);
    // Replaced if an error ends the thread, so it is not final.
    private volatile Thread thread;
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

    /**
     * Describes work whose result is needed. It takes its place in the queue once {@link Pending#then} is called.
     *
     * @param description completes "Could not ..." in the log if the work fails.
     */
    public <T> Pending<T> prepare(String description, Supplier<T> work) {
        return new Pending<>(this, description, work);
    }

    <T> void run(String description, Supplier<T> work, Consumer<T> success, Runnable failure) {
        this.queue.execute(() -> {
            T result;
            try {
                result = work.get();
            } catch (RuntimeException e) {
                this.log(description, e);
                this.mainThread.execute(failure);
                return;
            }
            this.mainThread.execute(() -> success.accept(result));
        });
    }

    boolean isDatabaseThread() {
        return Thread.currentThread() == this.thread;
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

    private Thread startThread(Runnable task) {
        this.thread = new Thread(task, "minigames-database");
        return this.thread;
    }

    private void log(String description, RuntimeException e) {
        this.logger.log(Level.SEVERE, "Could not " + description, e);
    }

}
