package com.noah.mg.cosmetics;

import com.google.common.collect.ImmutableList;
import com.noah.mg.Hub;
import com.noah.mg.cosmetics.hat.Hat;
import com.noah.mg.cosmetics.pets.*;
import com.noah.mg.cosmetics.trail.Trail;
import com.noah.mg.database.Database;
import com.noah.mg.player.SlimeCosmetic;
import com.noah.mg.player.SlimePlayer;
import org.bson.Document;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CosmeticManager {

    private final Logger LOGGER = Logger.getLogger("Cosmetics");
    private Database database;
    private List<Cosmetic> cosmetics;

    public CosmeticManager(Database database) {
        this.cosmetics = new ArrayList<>();
        this.database = database;

        LOGGER.info("Registering cosmetics...");
        this.registerAll(Hat.class);
        this.registerAll(Pet.class);
        this.registerAll(Trail.class);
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

    public List<SlimeCosmetic> loadActive(SlimePlayer player) {
        return this.loadActive(player.getUUID());
    }

    public List<SlimeCosmetic> loadActive(UUID uuid) {
        Document cosmetics = this.database.get("cosmetics")
                .find(new Document("uuid", uuid.toString()))
                .projection(new Document("active", 1))
                .first();
        if (cosmetics == null) return ImmutableList.of();

        List<Document> active = cosmetics.getList("active", Document.class);
        if (active == null) return ImmutableList.of();
        return active.stream()
                .map(cosmetic -> Hub.GSON.fromJson(cosmetic.toJson(), SlimeCosmetic.class))
                .collect(Collectors.toList());
    }

    public List<SlimeCosmetic> loadAll(SlimePlayer player) {
        return this.loadAll(player.getUUID());
    }

    public List<SlimeCosmetic> loadAll(UUID uuid) {
        Document cosmetics = this.database.get("cosmetics")
                .find(new Document("uuid", uuid.toString()))
                .projection(new Document("all", 1))
                .first();
        if (cosmetics == null) return ImmutableList.of();

        List<Document> active = cosmetics.getList("all", Document.class);
        if (active == null) return ImmutableList.of();
        return active.stream()
                .map(cosmetic -> Hub.GSON.fromJson(cosmetic.toJson(), SlimeCosmetic.class))
                .collect(Collectors.toList());
    }

    public List<Cosmetic> ofType(CosmeticType type) {
        return this.cosmetics.stream()
                .filter(actual -> actual.getType() == type)
                .collect(Collectors.toList());
    }

    public Cosmetic getCosmetic(CosmeticType type, String name) {
        return this.ofType(type).stream()
                .filter(cosmetic -> cosmetic.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

}
