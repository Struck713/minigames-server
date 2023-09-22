package com.noah.mg.cosmetics;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.Hub;
import com.noah.mg.cosmetics.hat.Hat;
import com.noah.mg.cosmetics.pets.Pet;
import com.noah.mg.cosmetics.trail.Trail;
import com.noah.mg.database.Database;
import com.noah.mg.database.Queries;
import com.noah.mg.player.SlimePlayer;
import org.bson.Document;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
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

    public void saveActive(SlimePlayer player, List<Cosmetic> cosmetics) {
        final MongoCollection<Document> cosmeticsCollection = this.database.get("cosmetics");
        Document cosmeticList = new Document();
        for (Cosmetic cosmetic : cosmetics) cosmeticList.put(cosmetic.getType().getKey(), cosmetic.getName());
        Document update = new Document("active", cosmeticList);
        cosmeticsCollection.updateOne(Filters.eq("uuid", player.getUUID().toString()), Queries.set(update), Queries.UPSERT);
    }

    public List<Cosmetic.Serialized> loadActive(SlimePlayer player) { return this.loadActive(player.getUUID()); }
    public List<Cosmetic.Serialized> loadActive(UUID uuid) {
        Document cosmetics = this.database.get("cosmetics")
                .find(Filters.eq("uuid", uuid.toString()))
                .projection(new Document("active", 1))
                .first();

        List<Cosmetic.Serialized> active = new ArrayList<>();
        if (cosmetics == null) return active;

        cosmetics = cosmetics.get("active", Document.class);
        for (Cosmetic.Type type : Cosmetic.Type.values()) {
            String name = cosmetics.getString(type.getKey());
            if (name == null) continue;
            System.out.println(name);
            active.add(new Cosmetic.Serialized(name, type));
        }
        return active;
    }

    public boolean hasCosmetic(SlimePlayer player, Cosmetic cosmetic) { return this.hasCosmetic(player.getUUID(), cosmetic); }
    public boolean hasCosmetic(UUID uuid, Cosmetic cosmetic) {
        final MongoCollection<Document> cosmeticsCollection = this.database.get("cosmetics");
        Document found = cosmeticsCollection.find(
                Filters.and(
                        Filters.eq("uuid", uuid.toString()),
                        Filters.in("all", cosmetic.serialize())
                )).first();
        return found != null;
    }

    public void addCosmetic(SlimePlayer player, Cosmetic cosmetic) { this.addCosmetic(player.getUUID(), cosmetic); }
    public void addCosmetic(UUID uuid, Cosmetic cosmetic) {
        final MongoCollection<Document> cosmeticsCollection = this.database.get("cosmetics");
        cosmeticsCollection.updateOne(Filters.eq("uuid", uuid.toString()), Queries.pushData(uuid, cosmetic.serialize(), "all"), Queries.UPSERT);
    }

    public List<Cosmetic.Serialized> loadAll(SlimePlayer player) { return this.loadAll(player.getUUID()); }
    public List<Cosmetic.Serialized> loadAll(UUID uuid) {
        Document cosmetics = this.database.get("cosmetics")
                .find(Filters.eq("uuid", uuid.toString()))
                .projection(new Document("all", 1))
                .first();
        if (cosmetics == null) return Collections.emptyList();

        List<Document> active = cosmetics.getList("all", Document.class);
        if (active == null) return Collections.emptyList();
        return active.stream()
                .map(cosmetic -> Hub.GSON.fromJson(cosmetic.toJson(), Cosmetic.Serialized.class))
                .collect(Collectors.toList());
    }

    public List<String> loadAllOfType(SlimePlayer player, Cosmetic.Type type) { return this.loadAllOfType(player.getUUID(), type); }
    public List<String> loadAllOfType(UUID uuid, Cosmetic.Type type) {
        Document cosmetics = this.database.get("cosmetics")
                .find(Filters.and(
                        Filters.eq("uuid", uuid.toString()),
                        Filters.elemMatch("all", Filters.eq("type", type.name()))
                ))
                .projection(new Document("all", 1))
                .first();
        if (cosmetics == null) return Collections.emptyList();

        List<Document> active = cosmetics.getList("all", Document.class);
        if (active == null) return Collections.emptyList();
        return active.stream()
                .map(cosmetic -> cosmetic.getString("name"))
                .collect(Collectors.toList());
    }

}
