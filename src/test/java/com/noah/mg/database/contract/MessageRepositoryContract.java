package com.noah.mg.database.contract;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public abstract class MessageRepositoryContract extends StoreContract {

    @Test
    void addedMessageIsListed() {
        store.messages().add("motd", "Welcome!");

        assertTrue(store.messages().findAll("motd").contains("Welcome!"));
    }

    @Test
    void removedMessageIsNoLongerListed() {
        store.messages().add("motd", "Keep");
        store.messages().add("motd", "Drop");

        store.messages().remove("motd", "Drop");

        assertEquals(java.util.List.of("Keep"), store.messages().findAll("motd"));
    }

    @Test
    void emptyTypeGivesAnEmptyListNotNull() {
        assertNotNull(store.messages().findAll("announcements"));
        assertTrue(store.messages().findAll("announcements").isEmpty());
    }

    @Test
    void typesAreIndependent() {
        store.messages().add("motd", "Welcome!");

        assertFalse(store.messages().findAll("changelog").contains("Welcome!"));
    }

}
