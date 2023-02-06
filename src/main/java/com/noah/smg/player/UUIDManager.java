package com.noah.smg.player;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.database.Database;
import com.noah.smg.hub.entity.entities.Bubba;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.profile.PlayerProfile;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public class UUIDManager {

    public static final Pattern UUID_PATTERN = Pattern.compile("[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}");

    private static Document create(UUID uuid, String name) {
        return new Document()
                .append("uuid", uuid.toString())
                .append("name", name)
                .append("previous", Collections.emptyList());
    }

    private Cache<UUID, String> uuidCache;
    private Database database;

    public UUIDManager(Database database) {
        this.database = database;
        this.uuidCache = CacheBuilder
                .newBuilder()
                .initialCapacity(0)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build();
    }

    public void record(UUID uuid, String name) {
        MongoCollection<Document> collection = this.database.get("names");
        String storedName = this.getName(uuid);
        if (storedName == null) {
            collection.insertOne(UUIDManager.create(uuid, name));
            return;
        }

        if (storedName.equals(name)) return;

        Document update = new Document();
        update.put("$push", new Document("previous", storedName));
        update.put("$set", new Document("name", name));
        collection.updateOne(Filters.eq("uuid", uuid.toString()), update);
    }

    public String getName(UUID uuid) {
        Map<UUID, String> uuidMap = uuidCache.asMap();
        if (uuidMap.containsKey(uuid)) {
            return uuidMap.get(uuid);
        }

        final MongoCollection<Document> collection = this.database.get("names");
        Document document = collection.find(new Document("uuid", uuid.toString())).first();
        if (document == null) return null;
        return document.getString("name");
    }

    public UUID getUUID(String name) {

        Map<UUID, String> uuidMap = uuidCache.asMap();
        if (uuidMap.containsValue(name)) {
            return uuidMap
                    .entrySet()
                    .stream()
                    .filter(e -> e.getValue().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(null)
                    .getKey();
        }

        final MongoCollection<Document> collection = this.database.get("names");
        Document document = collection.find(new Document("name", name)).first();
        if (document == null) return null;
        return UUID.fromString(document.getString("uuid"));
    }

    public PlayerProfile getPlayerProfile(UUID uuid) {
        Map<UUID, String> uuidMap = uuidCache.asMap();
        if (uuidMap.containsKey(uuid)) {
            String name = uuidMap.get(uuid);
            return Bukkit.createPlayerProfile(uuid, name);
        }

        final MongoCollection<Document> collection = this.database.get("names");
        Document document = collection.find(new Document("uuid", uuid.toString())).first();
        if (document == null) return null;
        return Bukkit.createPlayerProfile(UUID.fromString(document.getString("uuid")), document.getString("name"));
    }

}
