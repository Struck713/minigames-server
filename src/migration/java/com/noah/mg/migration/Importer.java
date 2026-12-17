package com.noah.mg.migration;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.database.postgres.SchemaMigrator;
import com.noah.mg.migration.Rows.*;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.punish.Punishment;
import org.postgresql.ds.PGSimpleDataSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.*;

/**
 * Reads the MongoDB data, cleans it, and writes it to an empty Postgres database in one
 * transaction. A dry run goes through the same steps and rolls back at the end.
 */
public final class Importer {

    private Importer() { }

    public static ImportReport run(ImportOptions options) throws SQLException {
        ImportReport report = new ImportReport();
        try (MongoClient client = MongoClients.create(options.mongoUrl())) {
            SourceData source = new MongoReader(client.getDatabase(options.mongoDatabase()), report, options.zone()).read();
            if (report.hasRejections()) return report;

            Plan plan = Plan.from(source, report);
            if (report.hasRejections()) return report;

            write(options, plan, report);
        }
        return report;
    }

    private static void write(ImportOptions options, Plan plan, ImportReport report) throws SQLException {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(options.postgresUrl());
        dataSource.setUser(options.postgresUser());
        dataSource.setPassword(options.postgresPassword());
        SchemaMigrator.migrate(dataSource); // its own committed transaction; safe to repeat

        try (Connection connection = DriverManager.getConnection(
                options.postgresUrl(), options.postgresUser(), options.postgresPassword())) {
            connection.setAutoCommit(false);
            try {
                if (playersExist(connection)) {
                    report.reject("players", "the players table already has rows; import only into an empty database");
                    connection.rollback();
                    return;
                }
                new Writer(connection, report).write(plan);
                if (options.dryRun()) {
                    connection.rollback();
                } else {
                    connection.commit();
                }
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static boolean playersExist(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT EXISTS (SELECT 1 FROM players)");
             var rs = statement.executeQuery()) {
            rs.next();
            return rs.getBoolean(1);
        }
    }

    record OwnedKit(UUID uuid, String game, String kit) { }
    record ActiveCosmetic(UUID uuid, Cosmetic.Type type, String name) { }
    record OwnedCosmeticRow(UUID uuid, Cosmetic.Type type, String name) { }

    /** The cleaned, de-duplicated data, ready to write. Every UUID here has a players row. */
    static final class Plan {

        final Map<UUID, SlimePlayer> players = new LinkedHashMap<>();
        final Map<UUID, String> names = new LinkedHashMap<>();
        final Map<UUID, List<String>> previousNames = new LinkedHashMap<>();
        final List<StatsRow> statistics = new ArrayList<>();
        final List<KitRow> kits = new ArrayList<>();
        final List<OwnedKit> ownedKits = new ArrayList<>();
        final List<ActiveCosmetic> activeCosmetics = new ArrayList<>();
        final List<OwnedCosmeticRow> ownedCosmetics = new ArrayList<>();
        final List<List<UUID>> friendships = new ArrayList<>();
        final List<List<UUID>> requests = new ArrayList<>();
        final List<PunishmentRow> punishments = new ArrayList<>();
        final List<LogData> logs = new ArrayList<>();
        final Map<String, List<String>> messages = new LinkedHashMap<>();

        static Plan from(SourceData source, ImportReport report) {
            Plan plan = new Plan();
            for (SlimePlayer player : source.players()) plan.players.put(player.getUUID(), player);

            planNames(source.names(), plan, report);
            planStatistics(source.statistics(), plan, report);
            planKits(source.kits(), plan, report);
            planCosmetics(source.cosmetics(), plan, report);
            planFriends(source.friends(), plan, report);
            planPunishments(source.punishments(), plan, report);
            planLogs(source.logs(), plan, report);
            planMessages(source.messages(), plan, report);
            plan.addPlaceholders(report);
            return plan;
        }

        private static void planNames(List<NameRow> rows, Plan plan, ImportReport report) {
            for (NameRow row : rows) {
                if (plan.names.containsKey(row.uuid())) {
                    report.merge("names", row.uuid() + " appears more than once; kept the first");
                } else if (row.name() == null) {
                    report.reject("names", row.uuid() + " has no name");
                } else {
                    plan.names.put(row.uuid(), row.name());
                    plan.previousNames.put(row.uuid(), row.previous());
                }
            }
            report.of("names").imported = plan.names.size();
        }

        private static void planStatistics(List<StatsRow> rows, Plan plan, ImportReport report) {
            Set<UUID> seen = new HashSet<>();
            for (StatsRow row : rows) {
                if (seen.add(row.uuid())) {
                    plan.statistics.add(row);
                } else {
                    report.merge("statistics", row.uuid() + " appears more than once; kept the first");
                }
            }
            report.of("statistics").imported = plan.statistics.size();
        }

        private static void planKits(List<KitRow> rows, Plan plan, ImportReport report) {
            for (KitRow row : rows) {
                if (row.game() == null) {
                    report.reject("kits", row.uuid() + " has a kit entry with no game");
                    continue;
                }
                plan.kits.add(row);
                Set<String> owned = new LinkedHashSet<>();
                for (String kit : row.owned()) {
                    if (kit == null) {
                        report.reject("kits", row.uuid() + " owns a null kit in " + row.game());
                    } else if (owned.add(kit)) {
                        plan.ownedKits.add(new OwnedKit(row.uuid(), row.game(), kit));
                    } else {
                        report.merge("kits", row.uuid() + " owns " + kit + " in " + row.game() + " twice");
                    }
                }
            }
            report.of("kits").imported = plan.kits.size();
        }

        private static void planCosmetics(List<CosmeticRow> rows, Plan plan, ImportReport report) {
            for (CosmeticRow row : rows) {
                for (Map.Entry<String, String> entry : row.active().entrySet()) {
                    Cosmetic.Type type = typeByKey(entry.getKey());
                    if (type == null || entry.getValue() == null) {
                        report.reject("cosmetics", row.uuid() + " has an unknown active cosmetic \"" + entry.getKey() + "\"");
                    } else {
                        plan.activeCosmetics.add(new ActiveCosmetic(row.uuid(), type, entry.getValue()));
                    }
                }

                Set<List<String>> owned = new HashSet<>();
                for (Rows.OwnedCosmetic cosmetic : row.owned()) {
                    Cosmetic.Type type = enumOrNull(Cosmetic.Type.class, cosmetic.type());
                    if (type == null || cosmetic.name() == null) {
                        report.reject("cosmetics", row.uuid() + " owns an unknown cosmetic " + cosmetic);
                    } else if (owned.add(List.of(type.name(), cosmetic.name()))) {
                        plan.ownedCosmetics.add(new OwnedCosmeticRow(row.uuid(), type, cosmetic.name()));
                    } else {
                        report.merge("cosmetics", row.uuid() + " owns " + cosmetic.name() + " twice");
                    }
                }
            }
            report.of("cosmetics").imported = rows.size();
        }

        private static void planFriends(List<FriendRow> rows, Plan plan, ImportReport report) {
            // Which players declared each friendship. One declaration is a one-sided friendship.
            Map<List<UUID>, Set<UUID>> declaredBy = new LinkedHashMap<>();
            for (FriendRow row : rows) {
                for (UUID other : row.friends()) {
                    if (other.equals(row.uuid())) {
                        report.reject("friends", row.uuid() + " lists themself as a friend");
                        continue;
                    }
                    List<UUID> pair = pair(row.uuid(), other);
                    if (!declaredBy.computeIfAbsent(pair, key -> new HashSet<>()).add(row.uuid())) {
                        report.merge("friends", row.uuid() + " lists " + other + " twice");
                    }
                }
            }
            for (Map.Entry<List<UUID>, Set<UUID>> entry : declaredBy.entrySet()) {
                if (entry.getValue().size() == 1) {
                    report.merge("friends", "one-sided friendship " + entry.getKey() + " made mutual");
                }
                plan.friendships.add(entry.getKey());
            }

            // Mongo records a request on both sides, so the same request is seen twice; keep it once.
            Set<List<UUID>> requests = new LinkedHashSet<>();
            for (FriendRow row : rows) {
                for (UUID sender : row.requests()) requests.add(List.of(sender, row.uuid()));
                for (UUID target : row.sentRequests()) requests.add(List.of(row.uuid(), target));
            }
            Set<List<UUID>> friendships = new HashSet<>(plan.friendships);
            for (List<UUID> request : requests) {
                if (friendships.contains(pair(request.get(0), request.get(1)))) {
                    report.merge("friends", "request " + request + " dropped: they are already friends");
                } else {
                    plan.requests.add(request);
                }
            }
            report.of("friends").imported = plan.friendships.size();
        }

        private static void planPunishments(List<PunishmentRow> rows, Plan plan, ImportReport report) {
            Set<String> bansAndMutes = new HashSet<>();
            for (PunishmentRow row : rows) {
                Punishment ban = keepOne(row.ban(), row.uuid(), Punishment.Type.BAN, bansAndMutes, report);
                Punishment mute = keepOne(row.mute(), row.uuid(), Punishment.Type.MUTED, bansAndMutes, report);
                for (Punishment warning : row.warnings()) {
                    if (warning.getIssued() == null) {
                        report.reject("punishments", row.uuid() + " has a warning with no issue date");
                    }
                }
                plan.punishments.add(new PunishmentRow(row.uuid(), ban, mute, row.warnings()));
            }
            report.of("punishments").imported = rows.size();
        }

        /** Only one active ban or mute is allowed per player; a second one is dropped. */
        private static Punishment keepOne(Punishment punishment, UUID uuid, Punishment.Type type,
                                          Set<String> seen, ImportReport report) {
            if (punishment == null) return null;
            if (punishment.getIssued() == null) {
                report.reject("punishments", uuid + " has a " + type + " with no issue date");
                return null;
            }
            if (!seen.add(uuid + ":" + type)) {
                report.merge("punishments", uuid + " has a second " + type + "; kept the first");
                return null;
            }
            return punishment;
        }

        private static void planLogs(List<LogData> rows, Plan plan, ImportReport report) {
            for (LogData log : rows) {
                if (log.getMessage() == null || log.getDate() == null) {
                    report.reject("logs", log.getUUID() + " has a log with no message or date");
                } else {
                    plan.logs.add(log);
                }
            }
            report.of("logs").imported = plan.logs.size();
        }

        private static void planMessages(List<MessageRow> rows, Plan plan, ImportReport report) {
            for (MessageRow row : rows) {
                if (row.type() == null) {
                    report.reject("messages", "a message document has no type");
                    continue;
                }
                List<String> items = plan.messages.computeIfAbsent(row.type(), type -> new ArrayList<>());
                for (String item : row.items()) {
                    if (item == null) {
                        report.reject("messages", row.type() + " has a null entry");
                    } else if (items.contains(item)) {
                        report.merge("messages", row.type() + " has \"" + item + "\" twice");
                    } else {
                        items.add(item);
                    }
                }
            }
            report.of("messages").imported = plan.messages.values().stream().mapToInt(List::size).sum();
        }

        /** Creates a placeholder player for each UUID that appears in other data but has no player row. */
        private void addPlaceholders(ImportReport report) {
            Set<UUID> referenced = new LinkedHashSet<>();
            referenced.addAll(this.names.keySet());
            this.statistics.forEach(row -> referenced.add(row.uuid()));
            this.kits.forEach(row -> referenced.add(row.uuid()));
            this.activeCosmetics.forEach(row -> referenced.add(row.uuid()));
            this.ownedCosmetics.forEach(row -> referenced.add(row.uuid()));
            this.punishments.forEach(row -> referenced.add(row.uuid()));
            this.logs.forEach(log -> referenced.add(log.getUUID()));
            this.friendships.forEach(referenced::addAll);
            this.requests.forEach(referenced::addAll);

            int created = 0;
            for (UUID uuid : referenced) {
                if (!this.players.containsKey(uuid)) {
                    this.players.put(uuid, SlimePlayer.restore(uuid, SlimeRank.MEMBER, 0, 0, 0, 0));
                    created++;
                }
            }
            if (created > 0) {
                report.note("created " + created + " placeholder players for UUIDs found only in other collections");
            }
            report.of("players").imported = this.players.size();
        }

        private static Cosmetic.Type typeByKey(String key) {
            for (Cosmetic.Type type : Cosmetic.Type.values()) {
                if (type.getKey().equals(key)) return type;
            }
            return null;
        }

        private static <E extends Enum<E>> E enumOrNull(Class<E> type, String name) {
            if (name == null) return null;
            try {
                return Enum.valueOf(type, name);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }

        /** Friendships are stored once per pair, so both orders map to the same key. */
        static List<UUID> pair(UUID a, UUID b) {
            return a.compareTo(b) <= 0 ? List.of(a, b) : List.of(b, a);
        }

    }

    /** Writes a plan on one connection. The caller owns the transaction. */
    static final class Writer {

        private final Connection connection;
        private final ImportReport report;

        Writer(Connection connection, ImportReport report) {
            this.connection = connection;
            this.report = report;
        }

        void write(Plan plan) throws SQLException {
            writePlayers(plan);
            writePreviousNames(plan);
            writeStatistics(plan);
            writeKits(plan);
            writeCosmetics(plan);
            writeFriends(plan);
            writePunishments(plan);
            writeLogs(plan);
            writeMessages(plan);
        }

        private void writePlayers(Plan plan) throws SQLException {
            try (PreparedStatement statement = this.connection.prepareStatement("""
                    INSERT INTO players (uuid, name, rank, coins, crates, level, exp)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """)) {
                for (SlimePlayer player : plan.players.values()) {
                    statement.setObject(1, player.getUUID());
                    statement.setString(2, plan.names.get(player.getUUID()));
                    statement.setString(3, player.getRank().name());
                    statement.setInt(4, player.getCoins());
                    statement.setInt(5, player.getCrates());
                    statement.setInt(6, player.getLevels().getLevel());
                    statement.setInt(7, player.getLevels().getExp());
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        }

        private void writePreviousNames(Plan plan) throws SQLException {
            try (PreparedStatement statement = this.connection.prepareStatement(
                    "INSERT INTO player_previous_names (player, name) VALUES (?, ?)")) {
                for (Map.Entry<UUID, List<String>> entry : plan.previousNames.entrySet()) {
                    for (String name : entry.getValue()) {
                        statement.setObject(1, entry.getKey());
                        statement.setString(2, name);
                        statement.addBatch();
                    }
                }
                statement.executeBatch();
            }
        }

        private void writeStatistics(Plan plan) throws SQLException {
            for (StatsRow row : plan.statistics) {
                if (row.time() != null) {
                    try (PreparedStatement statement = this.connection.prepareStatement(
                            "INSERT INTO player_time_stats (player, online, last) VALUES (?, ?, ?)")) {
                        statement.setObject(1, row.uuid());
                        statement.setLong(2, row.time().online());
                        statement.setLong(3, row.time().last());
                        statement.executeUpdate();
                    }
                }
                if (row.rewards() != null) {
                    try (PreparedStatement statement = this.connection.prepareStatement(
                            "INSERT INTO player_reward_stats (player, next_daily, last_daily, streak) VALUES (?, ?, ?, ?)")) {
                        statement.setObject(1, row.uuid());
                        statement.setLong(2, row.rewards().next());
                        statement.setLong(3, row.rewards().last());
                        statement.setInt(4, row.rewards().streak());
                        statement.executeUpdate();
                    }
                }
                for (GameRow game : row.games()) {
                    try (PreparedStatement statement = this.connection.prepareStatement(
                            "INSERT INTO player_game_stats (player, game, played, won) VALUES (?, ?, ?, ?)")) {
                        statement.setObject(1, row.uuid());
                        statement.setString(2, game.game());
                        statement.setInt(3, game.played());
                        statement.setInt(4, game.won());
                        statement.executeUpdate();
                    }
                }
            }
        }

        private void writeKits(Plan plan) throws SQLException {
            try (PreparedStatement defaults = this.connection.prepareStatement(
                         "INSERT INTO player_default_kits (player, game, kit) VALUES (?, ?, ?)");
                 PreparedStatement owned = this.connection.prepareStatement(
                         "INSERT INTO player_kits (player, game, kit) VALUES (?, ?, ?) ON CONFLICT DO NOTHING")) {
                for (KitRow row : plan.kits) {
                    if (row.defaultKit() == null) continue;
                    defaults.setObject(1, row.uuid());
                    defaults.setString(2, row.game());
                    defaults.setString(3, row.defaultKit());
                    defaults.addBatch();
                }
                defaults.executeBatch();

                for (OwnedKit kit : plan.ownedKits) {
                    owned.setObject(1, kit.uuid());
                    owned.setString(2, kit.game());
                    owned.setString(3, kit.kit());
                    owned.addBatch();
                }
                owned.executeBatch();
            }
        }

        private void writeCosmetics(Plan plan) throws SQLException {
            try (PreparedStatement active = this.connection.prepareStatement(
                         "INSERT INTO player_active_cosmetics (player, type, name) VALUES (?, ?, ?)");
                 PreparedStatement owned = this.connection.prepareStatement(
                         "INSERT INTO player_cosmetics (player, type, name) VALUES (?, ?, ?)")) {
                for (ActiveCosmetic cosmetic : plan.activeCosmetics) {
                    active.setObject(1, cosmetic.uuid());
                    active.setString(2, cosmetic.type().name());
                    active.setString(3, cosmetic.name());
                    active.addBatch();
                }
                active.executeBatch();

                for (OwnedCosmeticRow cosmetic : plan.ownedCosmetics) {
                    owned.setObject(1, cosmetic.uuid());
                    owned.setString(2, cosmetic.type().name());
                    owned.setString(3, cosmetic.name());
                    owned.addBatch();
                }
                owned.executeBatch();
            }
        }

        private void writeFriends(Plan plan) throws SQLException {
            try (PreparedStatement friendships = this.connection.prepareStatement("""
                         INSERT INTO friendships (player_a, player_b)
                         VALUES (LEAST(?::uuid, ?::uuid), GREATEST(?::uuid, ?::uuid))
                         ON CONFLICT DO NOTHING
                         """);
                 PreparedStatement requests = this.connection.prepareStatement(
                         "INSERT INTO friend_requests (sender, target) VALUES (?, ?) ON CONFLICT DO NOTHING")) {
                for (List<UUID> pair : plan.friendships) {
                    friendships.setObject(1, pair.get(0));
                    friendships.setObject(2, pair.get(1));
                    friendships.setObject(3, pair.get(0));
                    friendships.setObject(4, pair.get(1));
                    friendships.addBatch();
                }
                friendships.executeBatch();

                for (List<UUID> request : plan.requests) {
                    requests.setObject(1, request.get(0));
                    requests.setObject(2, request.get(1));
                    requests.addBatch();
                }
                requests.executeBatch();
            }
        }

        private void writePunishments(Plan plan) throws SQLException {
            try (PreparedStatement statement = this.connection.prepareStatement("""
                    INSERT INTO punishments (player, type, issuer_uuid, issuer_name, reason, issued, expires)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """)) {
                for (PunishmentRow row : plan.punishments) {
                    List<Punishment> all = new ArrayList<>();
                    if (row.ban() != null) all.add(row.ban());
                    if (row.mute() != null) all.add(row.mute());
                    all.addAll(row.warnings());
                    for (Punishment punishment : all) {
                        statement.setObject(1, row.uuid());
                        statement.setString(2, punishment.getPunishmentType().name());
                        statement.setObject(3, punishment.getIssuerUUID());
                        statement.setString(4, punishment.getIssuerName());
                        statement.setString(5, punishment.getReason());
                        statement.setTimestamp(6, new Timestamp(punishment.getIssued().getTime()));
                        statement.setTimestamp(7, punishment.getExpiration() == null ? null
                                : new Timestamp(punishment.getExpiration().getTime()));
                        statement.addBatch();
                    }
                }
                statement.executeBatch();
            }
        }

        private void writeLogs(Plan plan) throws SQLException {
            try (PreparedStatement statement = this.connection.prepareStatement(
                    "INSERT INTO logs (player, date, message, flags) VALUES (?, ?, ?, ?)")) {
                for (LogData log : plan.logs) {
                    String[] flags = log.getFlags().stream().map(Enum::name).toArray(String[]::new);
                    statement.setObject(1, log.getUUID());
                    statement.setTimestamp(2, new Timestamp(log.getDate().getTime()));
                    statement.setString(3, log.getMessage());
                    statement.setArray(4, this.connection.createArrayOf("text", flags));
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        }

        private void writeMessages(Plan plan) throws SQLException {
            try (PreparedStatement statement = this.connection.prepareStatement(
                    "INSERT INTO messages (type, text) VALUES (?, ?) ON CONFLICT DO NOTHING")) {
                for (Map.Entry<String, List<String>> entry : plan.messages.entrySet()) {
                    for (String text : entry.getValue()) {
                        statement.setString(1, entry.getKey());
                        statement.setString(2, text);
                        statement.addBatch();
                    }
                }
                statement.executeBatch();
            }
        }

    }

}
