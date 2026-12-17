package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.repository.KitRepository;
import org.bson.Document;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

class MongoKitRepository implements KitRepository {

    private final Database database;

    MongoKitRepository(Database database) {
        this.database = database;
    }

    private MongoCollection<Document> kits() {
        return this.database.get("kits");
    }

    @Override
    public OwnedKits find(UUID uuid, String game) {
        MongoCollection<Document> collection = this.kits();
        Document kitsDocument = collection.find(Filters.eq("uuid", uuid.toString())).first();
        if (kitsDocument == null) {
            kitsDocument = new Document("uuid", uuid.toString());
            collection.insertOne(kitsDocument);
        }

        Document gameDocument = kitsDocument.get(game, Document.class);
        if (gameDocument == null) return new OwnedKits(null, Collections.emptyList());

        List<String> owned = gameDocument.getList("own", String.class);
        if (owned == null) return new OwnedKits(null, Collections.emptyList());

        return new OwnedKits(gameDocument.getString("default"), owned);
    }

    @Override
    public void addOwned(UUID uuid, String game, String kit) {
        this.kits().updateOne(
                Filters.eq("uuid", uuid.toString()),
                Queries.pushData(uuid, kit, game + ".own"),
                Queries.UPSERT
        );
    }

}
