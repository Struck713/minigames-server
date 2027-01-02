package com.noah.mg.util.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ItemIdTest {

    @Test
    void everyIdIsReadBackFromWhatIsStoredOnTheItem() {
        for (ItemId id : ItemId.values()) assertEquals(id, ItemId.fromStored(id.name()));
    }

    @Test
    void aMissingOrUnknownValueIsNoId() {
        assertNull(ItemId.fromStored(null));
        assertNull(ItemId.fromStored("Knife"));
    }
}
