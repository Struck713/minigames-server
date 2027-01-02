package com.noah.mg.database;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Database work that has been described but not started. Managers return this instead of a value, so
 * that a caller cannot hold up the main thread by accident.
 * <p>
 * Nothing runs until {@link #then} or {@link #now} is called.
 */
public final class Pending<T> {

    private final DatabaseExecutor database;
    private final String description;
    private final Supplier<T> work;

    Pending(DatabaseExecutor database, String description, Supplier<T> work) {
        this.database = database;
        this.description = description;
        this.work = work;
    }

    /** Queues the work, then runs exactly one of these on the main thread. A failure is already logged. */
    public void then(Consumer<T> success, Runnable failure) {
        this.database.run(this.description, this.work, success, failure);
    }

    /**
     * Does the work here, as part of the database task that is running. This is how one task combines
     * what several managers read.
     *
     * @throws IllegalStateException on any other thread, which would have to wait for the database.
     */
    public T now() {
        if (!this.database.isDatabaseThread()) {
            throw new IllegalStateException("Tried to " + this.description + " outside the database thread");
        }
        return this.work.get();
    }

}
