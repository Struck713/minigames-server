package com.noah.mg.player;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.Database;
import com.noah.mg.database.Queries;
import com.noah.mg.game.kit.Kit;
import lombok.AllArgsConstructor;
import org.bson.Document;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class KitManager {

    private Database database;

    public void add(SlimePlayer player, String gameName, Kit kit) {
        final MongoCollection<Document> kitsCollection = this.database.get("kits");

        UUID uuid = player.getUUID();
        kitsCollection.updateOne(Filters.eq("uuid", uuid.toString()), Queries.pushData(uuid, kit.getName(), gameName + ".own"), Queries.UPSERT);
    }
//    public boolean has(SlimePlayer player, Kit kit) {
//        if (kit.getPrice() == 0) return true;
//
//        final MongoCollection<Document> kitsCollection = this.database.get("kits");
//        if (this.kits == null) return false;
//        return this.kits.contains(kit.getName());
//    }

    public void getDefault(SlimePlayer player, String gameName, Kit kit) {
        final MongoCollection<Document> kitsCollection = this.database.get("kits");

        UUID uuid = player.getUUID();
        Document kitsDocument = kitsCollection.find(Filters.eq("uuid", uuid.toString())).first();

        Document gameSpecificDocument = kitsDocument.get(gameName, Document.class);
        //if (gameSpecificDocument == null) return Collections.empty();
    }

    public List<String> load(SlimePlayer player, String gameName) {
        UUID uuid = player.getUUID();
        MongoCollection<Document> kitsCollection = this.database.get("kits");
        Document kitsDocument = kitsCollection.find(Filters.eq("uuid", uuid.toString())).first();
        if (kitsDocument == null) {
            kitsDocument = new Document("uuid", uuid.toString());
            kitsCollection.insertOne(kitsDocument);
        }

        Document gameSpecificDocument = kitsDocument.get(gameName, Document.class);
        if (gameSpecificDocument == null) return Collections.emptyList();

        List<String> kits = kitsDocument.getList(gameName, String.class);
        if (kits == null) return Collections.emptyList();
        return kits;
    }

}
