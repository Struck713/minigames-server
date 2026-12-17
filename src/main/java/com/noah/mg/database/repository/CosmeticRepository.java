package com.noah.mg.database.repository;

import com.noah.mg.cosmetics.Cosmetic;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CosmeticRepository {

    /** Active cosmetic name per type. Types with no active cosmetic are absent. */
    Map<Cosmetic.Type, String> findActive(UUID uuid);

    void saveActive(UUID uuid, Map<Cosmetic.Type, String> active);

    List<Cosmetic.Serialized> findOwned(UUID uuid);

    List<String> findOwnedNames(UUID uuid, Cosmetic.Type type);

    boolean owns(UUID uuid, Cosmetic cosmetic);

    void addOwned(UUID uuid, Cosmetic cosmetic);

}
