package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.repository.PlayerRepository;
import com.noah.mg.player.SlimePlayer;
import org.bson.Document;

import java.util.UUID;

class MongoPlayerRepository implements PlayerRepository {

    private final Database database;

    MongoPlayerRepository(Database database) {
        this.database = database;
    }

    @Override
    public SlimePlayer find(UUID uuid) {
        Document document = this.database.get("players").find(new Document("uuid", uuid.toString())).first();
        if (document == null) return null;
        return MongoCodec.decode(document, SlimePlayer.class);
    }

    @Override
    public void save(SlimePlayer player) {
        MongoCollection<Document> collection = this.database.get("players");
        collection.updateOne(Filters.eq("uuid", player.getUUID().toString()), Queries.set(MongoCodec.encode(player)), Queries.UPSERT);
    }

}
