package com.noah.mg.database;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class RepositoryFailureTest extends RepositoryTest {

    @Test
    void readsAndWritesThrowWhenTheDatabaseIsUnavailable() {
        store.close();

        assertThrows(RepositoryException.class, () -> store.messages().findAll("motd"));
        assertThrows(RepositoryException.class, () -> store.messages().add("motd", "Welcome!"));
        assertThrows(RepositoryException.class, () -> store.messages().remove("motd", "Welcome!"));
    }

}
