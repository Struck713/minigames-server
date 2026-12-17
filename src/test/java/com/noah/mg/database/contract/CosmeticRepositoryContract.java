package com.noah.mg.database.contract;

import com.noah.mg.cosmetics.Cosmetic;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class CosmeticRepositoryContract extends StoreContract {

    static Cosmetic cosmetic(String name, Cosmetic.Type type) {
        return new Cosmetic() {
            @Override public Material getMaterial() { return Material.STONE; }
            @Override public String getName() { return name; }
            @Override public String getDescription() { return ""; }
            @Override public String getCategory() { return ""; }
            @Override public Rarity getRarity() { return Rarity.COMMON; }
            @Override public Type getType() { return type; }
            @Override public com.noah.mg.cosmetics.CosmeticAdapter getAdapter() { return null; }
        };
    }

    @Test
    void noActiveCosmeticsWhenNothingSaved() {
        assertTrue(store.cosmetics().findActive(uuid()).isEmpty());
    }

    @Test
    void savedActiveCosmeticsAreReturned() {
        UUID id = uuid();
        store.cosmetics().saveActive(id, Map.of(Cosmetic.Type.HAT, "Crown"));

        Map<Cosmetic.Type, String> active = store.cosmetics().findActive(id);
        assertEquals("Crown", active.get(Cosmetic.Type.HAT));
        assertNull(active.get(Cosmetic.Type.PET));
    }

    @Test
    void ownershipIsRecordedPerCosmetic() {
        UUID id = uuid();
        Cosmetic crown = cosmetic("Crown", Cosmetic.Type.HAT);
        assertFalse(store.cosmetics().owns(id, crown));

        store.cosmetics().addOwned(id, crown);

        assertTrue(store.cosmetics().owns(id, crown));
        assertFalse(store.cosmetics().owns(id, cosmetic("Crown", Cosmetic.Type.PET)));
    }

    @Test
    void ownedCosmeticsCanBeListedByType() {
        UUID id = uuid();
        store.cosmetics().addOwned(id, cosmetic("Crown", Cosmetic.Type.HAT));
        store.cosmetics().addOwned(id, cosmetic("Dog", Cosmetic.Type.PET));

        assertEquals(2, store.cosmetics().findOwned(id).size());
        assertEquals(List.of("Crown"), store.cosmetics().findOwnedNames(id, Cosmetic.Type.HAT));
        assertTrue(store.cosmetics().findOwnedNames(id, Cosmetic.Type.TRAIL).isEmpty());
    }

}
