package com.noah.mg.player.punish;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.Database;
import com.noah.mg.database.Queries;
import com.noah.mg.database.Serializable;
import com.noah.mg.player.SlimePlayer;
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

    public PunishmentData load(SlimePlayer target) {
        return this.load(target.getUUID());
    }

    public PunishmentData load(UUID uuid) {
        Document punishmentDataCollection = this.database.get("punishments")
                .find(new Document("uuid", uuid.toString()))
                .first();

        return Serializable.from(
                punishmentDataCollection,
                new PunishmentData()
        );
    }

    public Punishment createBan(SlimePlayer player, UUID target, String reason, LocalDateTime expiration) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.BAN,
                reason,
                expiration == null ? null : Date.from(expiration.toInstant(ZoneOffset.UTC)),
                new Date()
        );
        final MongoCollection<Document> punishmentsCollection = this.database.get("punishments");
        punishmentsCollection.updateOne(Filters.eq("uuid", target.toString()), Queries.set(new Document("ban", punishment.serialize())), Queries.UPSERT);
        return punishment;
    }

    public void revokeBan(UUID target) {
        final MongoCollection<Document> punishmentsCollection = this.database.get("punishments");
        punishmentsCollection.updateOne(Filters.eq("uuid", target.toString()), Queries.unset("ban"), Queries.UPSERT);
    }

    public Punishment createMute(SlimePlayer player, UUID target, String reason, LocalDateTime expiration) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.MUTED,
                reason,
                expiration == null ? null : Date.from(expiration.toInstant(ZoneOffset.UTC)),
                new Date()
        );
        final MongoCollection<Document> punishmentsCollection = this.database.get("punishments");
        punishmentsCollection.updateOne(Filters.eq("uuid", target.toString()), Queries.set(new Document("mute", punishment.serialize())), Queries.UPSERT);
        return punishment;
    }

    public void revokeMute(UUID target) {
        final MongoCollection<Document> punishmentsCollection = this.database.get("punishments");
        punishmentsCollection.updateOne(Filters.eq("uuid", target.toString()), Queries.unset("mute"), Queries.UPSERT);
    }

    public Punishment createWarning(SlimePlayer player, UUID target, String reason) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.WARNING,
                reason,
                null,
                new Date()
        );
        final MongoCollection<Document> punishmentsCollection = this.database.get("punishments");
        punishmentsCollection.updateOne(Filters.eq("uuid", target.toString()), Queries.pushData(target, punishment.serialize(), "warnings"), Queries.UPSERT);
        return punishment;
    }

}
