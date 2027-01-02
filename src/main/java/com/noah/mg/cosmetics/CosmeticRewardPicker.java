package com.noah.mg.cosmetics;

import java.util.List;
import java.util.Optional;
import java.util.Random;

public final class CosmeticRewardPicker {

    private CosmeticRewardPicker() {}

    /** One of the available cosmetics that is not owned, each equally likely. Empty if all are owned. */
    public static Optional<Cosmetic> pick(List<Cosmetic> available, List<Cosmetic.Serialized> owned, Random random) {
        List<Cosmetic> unowned = available.stream()
                .filter(cosmetic -> owned.stream().noneMatch(stored ->
                        stored.getType() == cosmetic.getType() && stored.getName().equals(cosmetic.getName())))
                .toList();

        if (unowned.isEmpty()) return Optional.empty();
        return Optional.of(unowned.get(random.nextInt(unowned.size())));
    }

}
