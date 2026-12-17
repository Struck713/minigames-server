package com.noah.mg.database.contract;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class NameRepositoryContract extends StoreContract {

    @Test
    void unknownPlayerHasNoName() {
        assertNull(store.names().findName(uuid()));
        assertNull(store.names().findUuid("nobody"));
    }

    @Test
    void insertedNameCanBeFoundByUuidAndName() {
        UUID id = uuid();
        store.names().insert(id, "Steve");

        assertEquals("Steve", store.names().findName(id));
        assertEquals(id, store.names().findUuid("Steve"));
    }

    @Test
    void renameChangesTheName() {
        UUID id = uuid();
        store.names().insert(id, "Steve");

        store.names().rename(id, "Steve", "Alex");

        assertEquals("Alex", store.names().findName(id));
        assertEquals(id, store.names().findUuid("Alex"));
        assertNull(store.names().findUuid("Steve"));
    }

}
