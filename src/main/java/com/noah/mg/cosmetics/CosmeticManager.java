package com.noah.mg.cosmetics;

import com.noah.mg.cosmetics.hat.Hat;
import com.noah.mg.database.repository.CosmeticRepository;
import com.noah.mg.player.SlimePlayer;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CosmeticManager {

    private final Logger LOGGER = Logger.getLogger("Cosmetics");
    private CosmeticRepository repository;
    private List<Cosmetic> cosmetics;

    public CosmeticManager(CosmeticRepository repository) {
        this.cosmetics = new ArrayList<>();
        this.repository = repository;

        LOGGER.info("Registering cosmetics...");
        this.registerAll(Hat.class);
        // Pets and trails are not registered, so nobody is offered or shown one until they work.
        LOGGER.info("Registered " +  cosmetics.size() + " cosmetics.");

    }

    public <T extends Cosmetic> void registerAll(Class<T> clazz) {
        for (Field f : clazz.getFields()) {
            try {
                T cosmetic = (T) f.get(clazz);
                this.register(cosmetic);
            } catch (IllegalAccessException e) {
                LOGGER.info("Failed to register " + f + " from " + clazz.getName());
            }
        }
    }

    public void register(Cosmetic cosmetic) {
        this.cosmetics.add(cosmetic);
        LOGGER.info("| Registered cosmetic: " + cosmetic.getName());
    }

    public List<Cosmetic> ofType(Cosmetic.Type type) {
        return this.cosmetics.stream()
                .filter(actual -> actual.getType() == type)
                .collect(Collectors.toList());
    }

    public Cosmetic getCosmetic(Cosmetic.Type type, String name) {
        return this.ofType(type).stream()
                .filter(cosmetic -> cosmetic.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    /** Puts on a cosmetic the player picked and stores the choice at once. */
    public void choose(SlimePlayer player, Cosmetic cosmetic) {
        player.setActiveCosmetic(cosmetic);

        // Merged into what is stored, so a stored choice that is not being worn is not lost.
        Map<Cosmetic.Type, String> active = new EnumMap<>(Cosmetic.Type.class);
        active.putAll(this.repository.findActive(player.getUUID()));
        active.put(cosmetic.getType(), cosmetic.getName());
        this.repository.saveActive(player.getUUID(), active);
    }

    public List<Cosmetic.Serialized> loadActive(SlimePlayer player) { return this.loadActive(player.getUUID()); }
    public List<Cosmetic.Serialized> loadActive(UUID uuid) {
        Map<Cosmetic.Type, String> stored = this.repository.findActive(uuid);

        List<Cosmetic.Serialized> active = new ArrayList<>();
        for (Cosmetic.Type type : Cosmetic.Type.values()) {
            String name = stored.get(type);
            if (name == null) continue;
            active.add(new Cosmetic.Serialized(name, type));
        }
        return active;
    }

    public boolean hasCosmetic(SlimePlayer player, Cosmetic cosmetic) { return this.hasCosmetic(player.getUUID(), cosmetic); }
    public boolean hasCosmetic(UUID uuid, Cosmetic cosmetic) {
        return this.repository.owns(uuid, cosmetic);
    }

    public void addCosmetic(SlimePlayer player, Cosmetic cosmetic) { this.addCosmetic(player.getUUID(), cosmetic); }
    public void addCosmetic(UUID uuid, Cosmetic cosmetic) {
        this.repository.addOwned(uuid, cosmetic);
    }

    /** Gives the player a random cosmetic they do not own. Empty if they own every one. */
    public Optional<Cosmetic> unlockRandom(SlimePlayer player, Random random) {
        Optional<Cosmetic> unlocked = CosmeticRewardPicker.pick(this.cosmetics, this.loadAll(player), random);
        unlocked.ifPresent(cosmetic -> this.addCosmetic(player, cosmetic));
        return unlocked;
    }

    public List<Cosmetic.Serialized> loadAll(SlimePlayer player) { return this.loadAll(player.getUUID()); }
    public List<Cosmetic.Serialized> loadAll(UUID uuid) {
        return this.repository.findOwned(uuid);
    }

    public List<String> loadAllOfType(SlimePlayer player, Cosmetic.Type type) { return this.loadAllOfType(player.getUUID(), type); }
    public List<String> loadAllOfType(UUID uuid, Cosmetic.Type type) {
        return this.repository.findOwnedNames(uuid, type);
    }

}
