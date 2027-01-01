package com.noah.mg.database.contract;

import com.noah.mg.database.repository.DataStore;
import com.noah.mg.player.SlimePlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.UUID;

/**
 * Base for repository contract tests. Each backend supplies a fresh, empty store per test.
 * The same contracts run unchanged against every backend: the tests are written here once, and a
 * subclass such as {@code PostgresFriendRepositoryTest} only chooses the backend to run them on.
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

    /** The UUID of a player that is not stored. */
    protected static UUID uuid() {
        return UUID.randomUUID();
    }

    /** Stores a new player, as joining the server does, and returns their UUID. */
    protected UUID storedPlayer() {
        UUID uuid = uuid();
        this.store.players().save(new SlimePlayer(uuid));
        return uuid;
    }

}
