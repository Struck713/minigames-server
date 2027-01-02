package com.noah.mg.database.contract;

import com.noah.mg.database.repository.RepositoryException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class ParkourRepositoryContract extends StoreContract {

    @Test
    void onlyTheFirstCompletionIsNew() {
        UUID id = storedPlayer();

        assertTrue(store.parkour().recordFirstCompletion(id, "Castle"));
        assertFalse(store.parkour().recordFirstCompletion(id, "Castle"));
    }

    @Test
    void completionsAreSeparateForEachCourseAndPlayer() {
        UUID id = storedPlayer();
        store.parkour().recordFirstCompletion(id, "Castle");

        assertTrue(store.parkour().recordFirstCompletion(id, "Tower"));
        assertTrue(store.parkour().recordFirstCompletion(storedPlayer(), "Castle"));
    }

    @Test
    void completionByAnUnknownPlayerThrows() {
        UUID unknown = uuid();
        assertThrows(RepositoryException.class, () -> store.parkour().recordFirstCompletion(unknown, "Castle"));
        assertNull(store.players().find(unknown));
    }

}
