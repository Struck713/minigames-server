package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.repository.PunishmentRepository;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentData;
import org.bson.Document;

import java.util.UUID;

class MongoPunishmentRepository implements PunishmentRepository {

    private final Database database;

    MongoPunishmentRepository(Database database) {
        this.database = database;
    }

    private MongoCollection<Document> punishments() {
        return this.database.get("punishments");
    }

    @Override
    public PunishmentData find(UUID uuid) {
        Document document = this.punishments().find(new Document("uuid", uuid.toString())).first();
        if (document == null) return null;
        return MongoCodec.decode(document, PunishmentData.class);
    }

    @Override
    public void setBan(UUID uuid, Punishment ban) {
        this.set(uuid, "ban", ban);
    }

    @Override
    public void clearBan(UUID uuid) {
        this.punishments().updateOne(Filters.eq("uuid", uuid.toString()), Queries.unset("ban"), Queries.UPSERT);
    }

    @Override
    public void setMute(UUID uuid, Punishment mute) {
        this.set(uuid, "mute", mute);
    }

    @Override
    public void clearMute(UUID uuid) {
        this.punishments().updateOne(Filters.eq("uuid", uuid.toString()), Queries.unset("mute"), Queries.UPSERT);
    }

    @Override
    public void addWarning(UUID uuid, Punishment warning) {
        this.punishments().updateOne(
                Filters.eq("uuid", uuid.toString()),
                Queries.pushData(uuid, MongoCodec.encode(warning), "warnings"),
                Queries.UPSERT
        );
    }

    private void set(UUID uuid, String key, Punishment punishment) {
        this.punishments().updateOne(
                Filters.eq("uuid", uuid.toString()),
                Queries.set(new Document(key, MongoCodec.encode(punishment))),
                Queries.UPSERT
        );
    }

}
