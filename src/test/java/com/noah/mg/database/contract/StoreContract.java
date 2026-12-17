package com.noah.mg.database.contract;

import com.noah.mg.database.repository.DataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.UUID;

/**
 * Base for repository contract tests. Each backend supplies a fresh, empty store per test.
 * The same contracts run unchanged against every backend.
 */
public abstract class StoreContract {

    protected DataStore store;

    /** A new, empty store. Message types must already exist with an empty item list. */
    protected abstract DataStore newStore();

    @BeforeEach
    void open() {
        this.store = newStore();
    }

    @AfterEach
    void close() {
        this.store.close();
    }

    protected static UUID uuid() {
        return UUID.randomUUID();
    }

}
