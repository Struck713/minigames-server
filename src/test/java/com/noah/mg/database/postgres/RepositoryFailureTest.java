package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.DataStore;
import com.noah.mg.database.repository.RepositoryException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class RepositoryFailureTest {

    @Test
    void readsAndWritesThrowWhenTheDatabaseIsUnavailable() {
        DataStore store = PostgresContracts.newStore();
        store.close();

        assertThrows(RepositoryException.class, () -> store.messages().findAll("motd"));
        assertThrows(RepositoryException.class, () -> store.messages().add("motd", "Welcome!"));
        assertThrows(RepositoryException.class, () -> store.messages().remove("motd", "Welcome!"));
    }

}
