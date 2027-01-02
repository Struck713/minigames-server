package com.noah.mg.cosmetics;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class UnfinishedCosmeticsTest {

    private final CosmeticManager cosmeticManager = new CosmeticManager(null, null);

    @Test
    void petsAndTrailsAreNotOfferedOrLoaded() {
        assertEquals(List.of(), this.cosmeticManager.ofType(Cosmetic.Type.PET));
        assertEquals(List.of(), this.cosmeticManager.ofType(Cosmetic.Type.TRAIL));
        assertNull(this.cosmeticManager.getCosmetic(Cosmetic.Type.PET, "Balloon"));
        assertFalse(this.cosmeticManager.ofType(Cosmetic.Type.HAT).isEmpty());
    }
}
