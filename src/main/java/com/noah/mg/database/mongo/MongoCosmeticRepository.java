package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.Hub;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.database.repository.CosmeticRepository;
import org.bson.Document;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

class MongoCosmeticRepository implements CosmeticRepository {

    private final Database database;

    MongoCosmeticRepository(Database database) {
        this.database = database;
    }

    private MongoCollection<Document> cosmetics() {
        return this.database.get("cosmetics");
    }

    @Override
    public Map<Cosmetic.Type, String> findActive(UUID uuid) {
        Map<Cosmetic.Type, String> active = new EnumMap<>(Cosmetic.Type.class);
        Document document = this.cosmetics()
                .find(Filters.eq("uuid", uuid.toString()))
                .projection(new Document("active", 1))
                .first();
        if (document == null) return active;

        Document activeDocument = document.get("active", Document.class);
        for (Cosmetic.Type type : Cosmetic.Type.values()) {
            String name = activeDocument.getString(type.getKey());
            if (name != null) active.put(type, name);
        }
        return active;
    }

    @Override
    public void saveActive(UUID uuid, Map<Cosmetic.Type, String> active) {
        Document activeDocument = new Document();
        active.forEach((type, name) -> activeDocument.put(type.getKey(), name));
        this.cosmetics().updateOne(
                Filters.eq("uuid", uuid.toString()),
                Queries.set(new Document("active", activeDocument)),
                Queries.UPSERT
        );
    }

    @Override
    public List<Cosmetic.Serialized> findOwned(UUID uuid) {
        Document document = this.cosmetics()
                .find(Filters.eq("uuid", uuid.toString()))
                .projection(new Document("all", 1))
                .first();
        if (document == null) return Collections.emptyList();

        List<Document> owned = document.getList("all", Document.class);
        if (owned == null) return Collections.emptyList();
        return owned.stream()
                .map(cosmetic -> Hub.GSON.fromJson(cosmetic.toJson(), Cosmetic.Serialized.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> findOwnedNames(UUID uuid, Cosmetic.Type type) {
        Document document = this.cosmetics()
                .find(Filters.and(
                        Filters.eq("uuid", uuid.toString()),
                        Filters.elemMatch("all", Filters.eq("type", type.name()))
                ))
                .projection(new Document("all", 1))
                .first();
        if (document == null) return Collections.emptyList();

        List<Document> owned = document.getList("all", Document.class);
        if (owned == null) return Collections.emptyList();
        return owned.stream()
                .filter(cosmetic -> type.name().equals(cosmetic.getString("type")))
                .map(cosmetic -> cosmetic.getString("name"))
                .collect(Collectors.toList());
    }

    @Override
    public boolean owns(UUID uuid, Cosmetic cosmetic) {
        Document found = this.cosmetics().find(
                Filters.and(
                        Filters.eq("uuid", uuid.toString()),
                        Filters.in("all", encode(cosmetic))
                )).first();
        return found != null;
    }

    @Override
    public void addOwned(UUID uuid, Cosmetic cosmetic) {
        this.cosmetics().updateOne(
                Filters.eq("uuid", uuid.toString()),
                Queries.pushData(uuid, encode(cosmetic), "all"),
                Queries.UPSERT
        );
    }

    /** The stored form of an owned cosmetic: its name, then its type. */
    private static Document encode(Cosmetic cosmetic) {
        return new Document("name", cosmetic.getName())
                .append("type", cosmetic.getType().name());
    }

}
