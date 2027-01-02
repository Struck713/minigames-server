package com.noah.mg.database.contract;

import com.noah.mg.database.repository.KitRepository.OwnedKits;
import com.noah.mg.database.repository.RepositoryException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class KitRepositoryContract extends StoreContract {

    @Test
    void unknownPlayerOwnsNothing() {
        OwnedKits kits = store.kits().find(uuid(), "zombies");
        assertNull(kits.defaultKit());
        assertTrue(kits.owned().isEmpty());
    }

    @Test
    void addedKitIsOwnedForThatGameOnly() {
        UUID id = storedPlayer();
        store.kits().addOwned(id, "zombies", "Soldier");
        store.kits().addOwned(id, "zombies", "Medic");

        assertEquals(List.of("Soldier", "Medic"), store.kits().find(id, "zombies").owned());
        assertTrue(store.kits().find(id, "hungergames").owned().isEmpty());
    }

    @Test
    void purchaseTakesThePriceAndAddsTheKit() {
        UUID id = storedPlayer();

        // The stored balance is still 0: the 500 coins were earned since the last save.
        assertTrue(store.kits().purchase(id, "zombies", "Soldier", 500, 200));

        assertEquals(300, store.players().find(id).getCoins());
        assertEquals(List.of("Soldier"), store.kits().find(id, "zombies").owned());
    }

    @Test
    void purchaseWithoutEnoughCoinsChangesNothing() {
        UUID id = storedPlayer();

        assertFalse(store.kits().purchase(id, "zombies", "Soldier", 199, 200));

        assertEquals(0, store.players().find(id).getCoins());
        assertTrue(store.kits().find(id, "zombies").owned().isEmpty());
    }

    @Test
    void buyingAnOwnedKitChargesNothing() {
        UUID id = storedPlayer();
        assertTrue(store.kits().purchase(id, "zombies", "Soldier", 500, 200));

        assertFalse(store.kits().purchase(id, "zombies", "Soldier", 300, 200));

        assertEquals(300, store.players().find(id).getCoins());
    }

    @Test
    void addingAKitForAnUnknownPlayerThrows() {
        UUID unknown = uuid();
        assertThrows(RepositoryException.class, () -> store.kits().addOwned(unknown, "zombies", "Soldier"));
        assertNull(store.players().find(unknown));
    }

}
