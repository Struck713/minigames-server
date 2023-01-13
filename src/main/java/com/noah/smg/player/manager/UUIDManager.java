package com.noah.smg.player.manager;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mongodb.client.MongoCollection;
import com.noah.smg.database.Database;
import org.bson.Document;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class UUIDManager {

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

    public String getName(UUID uuid) {

        Map<UUID, String> uuidMap = uuidCache.asMap();
        if (uuidMap.containsKey(uuid)) {
            return uuidMap.get(uuid);
        }

        final MongoCollection<Document> collection = this.database.get("players");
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

        final MongoCollection<Document> collection = this.database.get("players");
        Document document = collection.find(new Document("name", name)).first();
        if (document == null) return null;
        return UUID.fromString(document.getString("uuid"));
    }

}
