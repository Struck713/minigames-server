package com.noah.mg.cosmetics;

import com.noah.mg.database.CosmeticRepository;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.Pending;
import com.noah.mg.player.SlimePlayer;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CosmeticManager {

    private final Logger LOGGER = Logger.getLogger("Cosmetics");
    private CosmeticRepository repository;
    private final DatabaseExecutor database;
    private List<Cosmetic> cosmetics;

    public CosmeticManager(CosmeticRepository repository, DatabaseExecutor database) {
        this.cosmetics = new ArrayList<>();
        this.repository = repository;
        this.database = database;

        LOGGER.info("Registering cosmetics...");
        this.registerAll(Hat.class);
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

        Cosmetic.Type type = cosmetic.getType();
        String name = cosmetic.getName();
        player.getStoredCosmetics().put(type, name);

        UUID uuid = player.getUUID();
        this.database.write("save the cosmetic choice of " + uuid, () -> {
            // Merged into what is stored, so a stored choice that is not being worn is not lost.
            Map<Cosmetic.Type, String> active = new EnumMap<>(Cosmetic.Type.class);
            active.putAll(this.repository.findActive(uuid));
            active.put(type, name);
            this.repository.saveActive(uuid, active);
        });
    }

    /** The cosmetics the player was wearing, at most one of each type. */
    public Pending<List<Cosmetic.Serialized>> findActive(UUID uuid) {
        return this.database.prepare("load the active cosmetics of " + uuid, () -> {
            Map<Cosmetic.Type, String> stored = this.repository.findActive(uuid);

            List<Cosmetic.Serialized> active = new ArrayList<>();
            for (Cosmetic.Type type : Cosmetic.Type.values()) {
                String name = stored.get(type);
                if (name == null) continue;
                active.add(new Cosmetic.Serialized(name, type));
            }
            return active;
        });
    }

    public Pending<Boolean> owns(UUID uuid, Cosmetic cosmetic) {
        return this.database.prepare("check whether " + uuid + " has " + cosmetic.getName(),
                () -> this.repository.owns(uuid, cosmetic));
    }

    public void addCosmetic(SlimePlayer player, Cosmetic cosmetic) { this.addCosmetic(player.getUUID(), cosmetic); }
    public void addCosmetic(UUID uuid, Cosmetic cosmetic) {
        this.database.write("give " + cosmetic.getName() + " to " + uuid, () -> this.repository.addOwned(uuid, cosmetic));
    }

    /**
     * Gives the player a random cosmetic they do not own. Picked and stored in one queued task, so
     * two crates opened in a row cannot give the same one.
     *
     * @param unlocked given empty if they own every one.
     */
    public void unlockRandom(SlimePlayer player, Random random, Consumer<Optional<Cosmetic>> unlocked, Runnable failed) {
        UUID uuid = player.getUUID();
        this.database.prepare("unlock a random cosmetic for " + uuid, () -> {
            Optional<Cosmetic> picked = pickUnowned(this.cosmetics, this.repository.findOwned(uuid), random);
            picked.ifPresent(cosmetic -> this.repository.addOwned(uuid, cosmetic));
            return picked;
        }).then(unlocked, failed);
    }

    /** One of the available cosmetics that is not owned, each equally likely. Empty if all are owned. */
    static Optional<Cosmetic> pickUnowned(List<Cosmetic> available, List<Cosmetic.Serialized> owned, Random random) {
        List<Cosmetic> unowned = available.stream()
                .filter(cosmetic -> owned.stream().noneMatch(stored ->
                        stored.getType() == cosmetic.getType() && stored.getName().equals(cosmetic.getName())))
                .toList();

        if (unowned.isEmpty()) return Optional.empty();
        return Optional.of(unowned.get(random.nextInt(unowned.size())));
    }

    public Pending<List<Cosmetic.Serialized>> findOwned(UUID uuid) {
        return this.database.prepare("load the cosmetics of " + uuid, () -> this.repository.findOwned(uuid));
    }

    public Pending<List<String>> findOwnedNames(UUID uuid, Cosmetic.Type type) {
        return this.database.prepare("load the " + type.getKey() + " cosmetics of " + uuid,
                () -> this.repository.findOwnedNames(uuid, type));
    }

}
