package com.noah.mg.cosmetics;

import com.noah.mg.cosmetics.hat.Hat;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CosmeticRewardPickerTest {

    private static final List<Cosmetic> AVAILABLE = List.of(Hat.NUTELLA, Hat.BREAD, Hat.CHEESE);

    @Test
    void onlyPicksCosmeticsThatAreNotOwned() {
        List<Cosmetic.Serialized> owned = List.of(owned(Hat.NUTELLA), owned(Hat.CHEESE));

        for (int seed = 0; seed < 20; seed++) {
            assertEquals(Optional.of(Hat.BREAD), CosmeticRewardPicker.pick(AVAILABLE, owned, new Random(seed)));
        }
    }

    @Test
    void picksNothingWhenEverythingIsOwned() {
        List<Cosmetic.Serialized> owned = List.of(owned(Hat.NUTELLA), owned(Hat.BREAD), owned(Hat.CHEESE));

        assertEquals(Optional.empty(), CosmeticRewardPicker.pick(AVAILABLE, owned, new Random(1)));
    }

    @Test
    void anOwnedCosmeticOfAnotherTypeWithTheSameNameDoesNotCount() {
        List<Cosmetic.Serialized> owned = List.of(new Cosmetic.Serialized(Hat.NUTELLA.getName(), Cosmetic.Type.PET));

        assertEquals(Optional.of(Hat.NUTELLA), CosmeticRewardPicker.pick(List.of(Hat.NUTELLA), owned, new Random(1)));
    }

    private static Cosmetic.Serialized owned(Cosmetic cosmetic) {
        return new Cosmetic.Serialized(cosmetic.getName(), cosmetic.getType());
    }
}
