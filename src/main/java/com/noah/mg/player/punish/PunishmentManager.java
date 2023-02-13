package com.noah.mg.player.punish;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.Database;
import com.noah.mg.database.Queries;
import com.noah.mg.database.Serializable;
import com.noah.mg.player.data.PlayerData;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.UUID;

public class PunishmentManager {

    private Database database;

    public PunishmentManager(Database database) {
        this.database = database;
    }

    public PlayerPunishmentData load(PlayerData target) {
        return this.load(target.getUUID());
    }

    public PlayerPunishmentData load(UUID uuid) {
        final MongoCollection<Document> punishmentCollection = this.database.get("punishments");
        Document punishmentDataCollection = punishmentCollection.find(new Document("uuid", uuid.toString())).first();
        return Serializable.from(
                punishmentCollection,
                punishmentDataCollection,
                new PlayerPunishmentData()
        );
    }

    public Punishment createNonExpiringPunishment(Punishment.Type type, PlayerData player, UUID target, String reason) {
        return this.createExpiringPunishment(type, player, target, reason, null);
    }

    public Punishment createExpiringPunishment(Punishment.Type type, PlayerData player, UUID target, String reason, LocalDateTime expiration) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                type,
                reason,
                expiration == null ? null : Date.from(expiration.toInstant(ZoneOffset.UTC)),
                new Date()
        );
        final MongoCollection<Document> punishmentsCollection = this.database.get("punishments");
        punishmentsCollection.updateOne(Filters.eq("uuid", target.toString()), Queries.pushData(target, punishment.serialize(), "punishments"), Queries.UPSERT);
        return punishment;
    }


}
