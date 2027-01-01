package com.noah.mg.migration;

import com.mongodb.client.MongoDatabase;
import com.noah.mg.migration.Rows.*;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.punish.Punishment;
import org.bson.Document;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reads the legacy collections. A malformed value is reported and its row left out, which
 * stops the whole import: nothing is written until the source data is clean.
 */
final class MongoReader {

    private final MongoDatabase database;
    private final ImportReport.Builder report = new ImportReport.Builder();
    private final ZoneId zone;

    MongoReader(MongoDatabase database, ZoneId zone) {
        this.database = database;
        this.zone = zone;
    }

    /** Reads every collection. Call once per reader. */
    Step<SourceData> read() {
        SourceData source = new SourceData(
                players(), names(), statistics(), kits(), cosmetics(),
                friends(), punishments(), logs(), messages()
        );
        return new Step<>(source, this.report.build());
    }

    private List<Document> docs(String collection) {
        List<Document> docs = this.database.getCollection(collection).find().into(new ArrayList<>());
        this.report.source(collection, docs.size());
        return docs;
    }

    private List<SlimePlayer> players() {
        Map<UUID, SlimePlayer> players = new LinkedHashMap<>();
        for (Document doc : docs("players")) {
            UUID uuid = uuid("players", doc.get("uuid"));
            if (uuid == null) continue;
            if (players.containsKey(uuid)) {
                this.report.merge("players", uuid + " appears more than once; kept the first");
                continue;
            }

            SlimeRank rank;
            try {
                rank = doc.get("rank") == null ? SlimeRank.MEMBER : SlimeRank.valueOf(doc.getString("rank"));
            } catch (IllegalArgumentException e) {
                this.report.reject("players", uuid + " has an unknown rank " + doc.get("rank"));
                continue;
            }

            Document levels = doc.get("levels", Document.class);
            players.put(uuid, SlimePlayer.restore(uuid, rank,
                    intOf(doc, "coins"), intOf(doc, "crates"),
                    levels == null ? 0 : intOf(levels, "level"),
                    levels == null ? 0 : intOf(levels, "exp")));
        }
        return new ArrayList<>(players.values());
    }

    private List<NameRow> names() {
        List<NameRow> rows = new ArrayList<>();
        for (Document doc : docs("names")) {
            UUID uuid = uuid("names", doc.get("uuid"));
            if (uuid == null) continue;
            List<String> previous = doc.getList("previous", String.class);
            rows.add(new NameRow(uuid, doc.getString("name"), previous == null ? List.of() : previous));
        }
        return rows;
    }

    private List<StatsRow> statistics() {
        List<StatsRow> rows = new ArrayList<>();
        for (Document doc : docs("statistics")) {
            UUID uuid = uuid("statistics", doc.get("uuid"));
            if (uuid == null) continue;

            TimeRow time = null;
            Document timeDoc = doc.get("time", Document.class);
            if (timeDoc != null) time = new TimeRow(longOf(timeDoc, "online"), longOf(timeDoc, "last"));

            RewardRow rewards = null;
            Document rewardsDoc = doc.get("rewards", Document.class);
            if (rewardsDoc != null) {
                rewards = new RewardRow(longOf(rewardsDoc, "nextDailyReward"),
                        longOf(rewardsDoc, "lastDailyReward"), intOf(rewardsDoc, "streakDailyReward"));
            }

            List<GameRow> games = new ArrayList<>();
            Document gameDoc = doc.get("game", Document.class);
            if (gameDoc != null) {
                for (String game : gameDoc.keySet()) {
                    Document stats = gameDoc.get(game, Document.class);
                    if (stats != null) games.add(new GameRow(game, intOf(stats, "played"), intOf(stats, "won")));
                }
            }
            rows.add(new StatsRow(uuid, time, rewards, games));
        }
        return rows;
    }

    private List<KitRow> kits() {
        List<KitRow> rows = new ArrayList<>();
        for (Document doc : docs("kits")) {
            UUID uuid = uuid("kits", doc.get("uuid"));
            if (uuid == null) continue;
            for (String key : doc.keySet()) {
                if (key.equals("_id") || key.equals("uuid")) continue;
                Document game = doc.get(key, Document.class);
                if (game == null) continue;
                List<String> owned = game.getList("own", String.class);
                rows.add(new KitRow(uuid, key, game.getString("default"), owned == null ? List.of() : owned));
            }
        }
        return rows;
    }

    private List<CosmeticRow> cosmetics() {
        List<CosmeticRow> rows = new ArrayList<>();
        for (Document doc : docs("cosmetics")) {
            UUID uuid = uuid("cosmetics", doc.get("uuid"));
            if (uuid == null) continue;

            Map<String, String> active = new LinkedHashMap<>();
            Document activeDoc = doc.get("active", Document.class);
            if (activeDoc != null) {
                for (String key : activeDoc.keySet()) active.put(key, activeDoc.getString(key));
            }

            List<OwnedCosmetic> owned = new ArrayList<>();
            List<Document> all = doc.getList("all", Document.class);
            if (all != null) {
                for (Document cosmetic : all) {
                    owned.add(new OwnedCosmetic(cosmetic.getString("name"), cosmetic.getString("type")));
                }
            }
            rows.add(new CosmeticRow(uuid, active, owned));
        }
        return rows;
    }

    private List<FriendRow> friends() {
        List<FriendRow> rows = new ArrayList<>();
        for (Document doc : docs("friends")) {
            UUID uuid = uuid("friends", doc.get("uuid"));
            if (uuid == null) continue;
            rows.add(new FriendRow(uuid,
                    uuids("friends", doc.getList("friends", Object.class)),
                    uuids("friends", doc.getList("requests", Object.class)),
                    uuids("friends", doc.getList("sentRequests", Object.class))));
        }
        return rows;
    }

    private List<PunishmentRow> punishments() {
        List<PunishmentRow> rows = new ArrayList<>();
        for (Document doc : docs("punishments")) {
            UUID uuid = uuid("punishments", doc.get("uuid"));
            if (uuid == null) continue;

            Punishment ban = punishment(uuid, doc.get("ban", Document.class));
            Punishment mute = punishment(uuid, doc.get("mute", Document.class));
            List<Punishment> warnings = new ArrayList<>();
            List<Document> warningDocs = doc.getList("warnings", Document.class);
            if (warningDocs != null) {
                for (Document warning : warningDocs) {
                    Punishment parsed = punishment(uuid, warning);
                    if (parsed != null) warnings.add(parsed);
                }
            }
            rows.add(new PunishmentRow(uuid, ban, mute, warnings));
        }
        return rows;
    }

    private List<LogData> logs() {
        List<LogData> logs = new ArrayList<>();
        for (Document doc : docs("logs")) {
            UUID uuid = uuid("logs", doc.get("uuid"));
            if (uuid == null) continue;
            try {
                Date date = PunishmentDates.parse(doc.get("date"), this.zone);
                List<String> flagNames = doc.getList("flags", String.class);
                List<LogData.Flags> flags = new ArrayList<>();
                if (flagNames != null) {
                    for (String name : flagNames) flags.add(LogData.Flags.valueOf(name));
                }
                logs.add(new LogData(uuid, date, doc.getString("message"), flags));
            } catch (IllegalArgumentException e) {
                this.report.reject("logs", uuid + " has a bad entry: " + e.getMessage());
            }
        }
        return logs;
    }

    private List<MessageRow> messages() {
        List<MessageRow> rows = new ArrayList<>();
        for (Document doc : docs("messages")) {
            String type = doc.getString("type");
            List<String> items = doc.getList("items", String.class);
            rows.add(new MessageRow(type, items == null ? List.of() : items));
        }
        return rows;
    }

    /** @return the punishment, or {@code null} if absent or rejected. */
    private Punishment punishment(UUID owner, Document doc) {
        if (doc == null) return null;
        String collection = "punishments";
        try {
            Object issuer = doc.get("issuerUUID");
            UUID issuerUuid = issuer == null ? null : UUID.fromString(issuer.toString());
            Punishment.Type type = Punishment.Type.valueOf(doc.getString("punishmentType"));
            return new Punishment(
                    issuerUuid,
                    doc.getString("issuerName"),
                    type,
                    doc.getString("reason"),
                    PunishmentDates.parse(doc.get("expiration"), this.zone),
                    PunishmentDates.parse(doc.get("issued"), this.zone)
            );
        } catch (IllegalArgumentException | NullPointerException e) {
            this.report.reject(collection, owner + " has a bad punishment: " + e.getMessage());
            return null;
        }
    }

    private UUID uuid(String collection, Object value) {
        if (value == null) {
            this.report.reject(collection, "a document has no uuid");
            return null;
        }
        try {
            return UUID.fromString(value.toString());
        } catch (IllegalArgumentException e) {
            this.report.reject(collection, "\"" + value + "\" is not a UUID");
            return null;
        }
    }

    private List<UUID> uuids(String collection, List<Object> values) {
        List<UUID> out = new ArrayList<>();
        if (values == null) return out;
        for (Object value : values) {
            UUID uuid = uuid(collection, value);
            if (uuid != null) out.add(uuid);
        }
        return out;
    }

    private static int intOf(Document doc, String key) {
        Object value = doc.get(key);
        return value instanceof Number number ? number.intValue() : 0;
    }

    private static long longOf(Document doc, String key) {
        Object value = doc.get(key);
        return value instanceof Number number ? number.longValue() : 0L;
    }

}
