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
import java.util.stream.Stream;

/**
 * Reads the MongoDB data, cleans it, and writes it to an empty Postgres database in one
 * transaction. A dry run goes through the same steps and rolls back at the end.
 */
public final class Importer {

    private Importer() { }

    public static ImportReport run(ImportOptions options) throws SQLException {
        try (MongoClient client = MongoClients.create(options.mongoUrl())) {
            Step<SourceData> source = new MongoReader(client.getDatabase(options.mongoDatabase()), options.zone()).read();
            if (source.report().hasRejections()) return source.report();

            Step<Plan> plan = Plan.from(source.value());
            ImportReport report = source.report().plus(plan.report());
            if (report.hasRejections()) return report;

            return report.plus(write(options, plan.value()));
        }
    }

    private static ImportReport write(ImportOptions options, Plan plan) throws SQLException {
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
                    connection.rollback();
                    ImportReport.Builder report = new ImportReport.Builder();
                    report.reject("players", "the players table already has rows; import only into an empty database");
                    return report.build();
                }
                new Writer(connection).write(plan);
                if (options.dryRun()) {
                    connection.rollback();
                } else {
                    connection.commit();
                }
                return ImportReport.EMPTY;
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

    record PlannedNames(Map<UUID, String> current, Map<UUID, List<String>> previous) { }
    record PlannedKits(List<KitRow> rows, List<OwnedKit> owned) { }
    record PlannedCosmetics(List<ActiveCosmetic> active, List<OwnedCosmeticRow> owned) { }
    record PlannedFriends(List<List<UUID>> friendships, List<List<UUID>> requests) { }

    /**
     * The cleaned, de-duplicated data, ready to write. Every UUID here has a players row.
     * Each step below builds and returns its own result; none of them changes its arguments.
     */
    record Plan(
            Map<UUID, SlimePlayer> players,
            PlannedNames names,
            List<StatsRow> statistics,
            PlannedKits kits,
            PlannedCosmetics cosmetics,
            PlannedFriends friends,
            List<PunishmentRow> punishments,
            List<LogData> logs,
            Map<String, List<String>> messages
    ) {

        static Step<Plan> from(SourceData source) {
            Step<PlannedNames> names = planNames(source.names());
            Step<List<StatsRow>> statistics = planStatistics(source.statistics());
            Step<PlannedKits> kits = planKits(source.kits());
            Step<PlannedCosmetics> cosmetics = planCosmetics(source.cosmetics());
            Step<PlannedFriends> friends = planFriends(source.friends());
            Step<List<PunishmentRow>> punishments = planPunishments(source.punishments());
            Step<List<LogData>> logs = planLogs(source.logs());
            Step<Map<String, List<String>>> messages = planMessages(source.messages());

            // Every UUID the other steps kept, which all need a players row to reference.
            Set<UUID> referenced = new LinkedHashSet<>(names.value().current().keySet());
            statistics.value().forEach(row -> referenced.add(row.uuid()));
            kits.value().rows().forEach(row -> referenced.add(row.uuid()));
            cosmetics.value().active().forEach(row -> referenced.add(row.uuid()));
            cosmetics.value().owned().forEach(row -> referenced.add(row.uuid()));
            punishments.value().forEach(row -> referenced.add(row.uuid()));
            logs.value().forEach(log -> referenced.add(log.getUUID()));
            friends.value().friendships().forEach(referenced::addAll);
            friends.value().requests().forEach(referenced::addAll);
            Step<Map<UUID, SlimePlayer>> players = planPlayers(source.players(), referenced);

            Plan plan = new Plan(players.value(), names.value(), statistics.value(), kits.value(),
                    cosmetics.value(), friends.value(), punishments.value(), logs.value(), messages.value());
            ImportReport report = Stream.of(names, statistics, kits, cosmetics, friends, punishments, logs, messages, players)
                    .map(Step::report)
                    .reduce(ImportReport.EMPTY, ImportReport::plus);
            return new Step<>(plan, report);
        }

        private static Step<PlannedNames> planNames(List<NameRow> rows) {
            ImportReport.Builder report = new ImportReport.Builder();
            Map<UUID, String> current = new LinkedHashMap<>();
            Map<UUID, List<String>> previous = new LinkedHashMap<>();
            for (NameRow row : rows) {
                if (current.containsKey(row.uuid())) {
                    report.merge("names", row.uuid() + " appears more than once; kept the first");
                } else if (row.name() == null) {
                    report.reject("names", row.uuid() + " has no name");
                } else {
                    current.put(row.uuid(), row.name());
                    previous.put(row.uuid(), row.previous());
                }
            }
            report.imported("names", current.size());
            return new Step<>(new PlannedNames(current, previous), report.build());
        }

        private static Step<List<StatsRow>> planStatistics(List<StatsRow> rows) {
            ImportReport.Builder report = new ImportReport.Builder();
            List<StatsRow> kept = new ArrayList<>();
            Set<UUID> seen = new HashSet<>();
            for (StatsRow row : rows) {
                if (seen.add(row.uuid())) {
                    kept.add(row);
                } else {
                    report.merge("statistics", row.uuid() + " appears more than once; kept the first");
                }
            }
            report.imported("statistics", kept.size());
            return new Step<>(kept, report.build());
        }

        private static Step<PlannedKits> planKits(List<KitRow> rows) {
            ImportReport.Builder report = new ImportReport.Builder();
            List<KitRow> kept = new ArrayList<>();
            List<OwnedKit> ownedKits = new ArrayList<>();
            for (KitRow row : rows) {
                if (row.game() == null) {
                    report.reject("kits", row.uuid() + " has a kit entry with no game");
                    continue;
                }
                kept.add(row);
                Set<String> owned = new LinkedHashSet<>();
                for (String kit : row.owned()) {
                    if (kit == null) {
                        report.reject("kits", row.uuid() + " owns a null kit in " + row.game());
                    } else if (owned.add(kit)) {
                        ownedKits.add(new OwnedKit(row.uuid(), row.game(), kit));
                    } else {
                        report.merge("kits", row.uuid() + " owns " + kit + " in " + row.game() + " twice");
                    }
                }
            }
            report.imported("kits", kept.size());
            return new Step<>(new PlannedKits(kept, ownedKits), report.build());
        }

        private static Step<PlannedCosmetics> planCosmetics(List<CosmeticRow> rows) {
            ImportReport.Builder report = new ImportReport.Builder();
            List<ActiveCosmetic> active = new ArrayList<>();
            List<OwnedCosmeticRow> ownedCosmetics = new ArrayList<>();
            for (CosmeticRow row : rows) {
                for (Map.Entry<String, String> entry : row.active().entrySet()) {
                    Cosmetic.Type type = typeByKey(entry.getKey());
                    if (type == null || entry.getValue() == null) {
                        report.reject("cosmetics", row.uuid() + " has an unknown active cosmetic \"" + entry.getKey() + "\"");
                    } else {
                        active.add(new ActiveCosmetic(row.uuid(), type, entry.getValue()));
                    }
                }

                Set<List<String>> owned = new HashSet<>();
                for (Rows.OwnedCosmetic cosmetic : row.owned()) {
                    Cosmetic.Type type = enumOrNull(Cosmetic.Type.class, cosmetic.type());
                    if (type == null || cosmetic.name() == null) {
                        report.reject("cosmetics", row.uuid() + " owns an unknown cosmetic " + cosmetic);
                    } else if (owned.add(List.of(type.name(), cosmetic.name()))) {
                        ownedCosmetics.add(new OwnedCosmeticRow(row.uuid(), type, cosmetic.name()));
                    } else {
                        report.merge("cosmetics", row.uuid() + " owns " + cosmetic.name() + " twice");
                    }
                }
            }
            report.imported("cosmetics", rows.size());
            return new Step<>(new PlannedCosmetics(active, ownedCosmetics), report.build());
        }

        private static Step<PlannedFriends> planFriends(List<FriendRow> rows) {
            ImportReport.Builder report = new ImportReport.Builder();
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
            Set<List<UUID>> friendships = new LinkedHashSet<>();
            for (Map.Entry<List<UUID>, Set<UUID>> entry : declaredBy.entrySet()) {
                if (entry.getValue().size() == 1) {
                    report.merge("friends", "one-sided friendship " + entry.getKey() + " made mutual");
                }
                friendships.add(entry.getKey());
            }

            // Mongo records a request on both sides, so the same request is seen twice; keep it once.
            Set<List<UUID>> requests = new LinkedHashSet<>();
            for (FriendRow row : rows) {
                for (UUID sender : row.requests()) requests.add(List.of(sender, row.uuid()));
                for (UUID target : row.sentRequests()) requests.add(List.of(row.uuid(), target));
            }
            List<List<UUID>> pending = new ArrayList<>();
            for (List<UUID> request : requests) {
                if (friendships.contains(pair(request.get(0), request.get(1)))) {
                    report.merge("friends", "request " + request + " dropped: they are already friends");
                } else {
                    pending.add(request);
                }
            }
            report.imported("friends", friendships.size());
            return new Step<>(new PlannedFriends(List.copyOf(friendships), pending), report.build());
        }

        private static Step<List<PunishmentRow>> planPunishments(List<PunishmentRow> rows) {
            ImportReport.Builder report = new ImportReport.Builder();
            List<PunishmentRow> kept = new ArrayList<>();
            Set<String> bansAndMutes = new HashSet<>();
            for (PunishmentRow row : rows) {
                // Only one active ban or mute is allowed per player; a second one is dropped.
                Map<Punishment.Type, Punishment> active = new EnumMap<>(Punishment.Type.class);
                for (Punishment.Type type : List.of(Punishment.Type.BAN, Punishment.Type.MUTED)) {
                    Punishment punishment = type == Punishment.Type.BAN ? row.ban() : row.mute();
                    if (punishment == null) continue;
                    if (punishment.getIssued() == null) {
                        report.reject("punishments", row.uuid() + " has a " + type + " with no issue date");
                    } else if (!bansAndMutes.add(row.uuid() + ":" + type)) {
                        report.merge("punishments", row.uuid() + " has a second " + type + "; kept the first");
                    } else {
                        active.put(type, punishment);
                    }
                }
                for (Punishment warning : row.warnings()) {
                    if (warning.getIssued() == null) {
                        report.reject("punishments", row.uuid() + " has a warning with no issue date");
                    }
                }
                kept.add(new PunishmentRow(row.uuid(), active.get(Punishment.Type.BAN),
                        active.get(Punishment.Type.MUTED), row.warnings()));
            }
            report.imported("punishments", rows.size());
            return new Step<>(kept, report.build());
        }

        private static Step<List<LogData>> planLogs(List<LogData> rows) {
            ImportReport.Builder report = new ImportReport.Builder();
            List<LogData> kept = new ArrayList<>();
            for (LogData log : rows) {
                if (log.getMessage() == null || log.getDate() == null) {
                    report.reject("logs", log.getUUID() + " has a log with no message or date");
                } else {
                    kept.add(log);
                }
            }
            report.imported("logs", kept.size());
            return new Step<>(kept, report.build());
        }

        private static Step<Map<String, List<String>>> planMessages(List<MessageRow> rows) {
            ImportReport.Builder report = new ImportReport.Builder();
            Map<String, List<String>> messages = new LinkedHashMap<>();
            for (MessageRow row : rows) {
                if (row.type() == null) {
                    report.reject("messages", "a message document has no type");
                    continue;
                }
                List<String> items = messages.computeIfAbsent(row.type(), type -> new ArrayList<>());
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
            report.imported("messages", messages.values().stream().mapToInt(List::size).sum());
            return new Step<>(messages, report.build());
        }

        /** The stored players, plus a placeholder for each referenced UUID that has no player row. */
        private static Step<Map<UUID, SlimePlayer>> planPlayers(List<SlimePlayer> stored, Set<UUID> referenced) {
            ImportReport.Builder report = new ImportReport.Builder();
            Map<UUID, SlimePlayer> players = new LinkedHashMap<>();
            for (SlimePlayer player : stored) players.put(player.getUUID(), player);

            List<UUID> missing = referenced.stream().filter(uuid -> !players.containsKey(uuid)).toList();
            for (UUID uuid : missing) players.put(uuid, SlimePlayer.restore(uuid, SlimeRank.MEMBER, 0, 0, 0, 0));
            if (!missing.isEmpty()) {
                report.note("created " + missing.size() + " placeholder players for UUIDs found only in other collections");
            }
            report.imported("players", players.size());
            return new Step<>(players, report.build());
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

        Writer(Connection connection) {
            this.connection = connection;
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
                for (SlimePlayer player : plan.players().values()) {
                    statement.setObject(1, player.getUUID());
                    statement.setString(2, plan.names().current().get(player.getUUID()));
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
                for (Map.Entry<UUID, List<String>> entry : plan.names().previous().entrySet()) {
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
            for (StatsRow row : plan.statistics()) {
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
                for (KitRow row : plan.kits().rows()) {
                    if (row.defaultKit() == null) continue;
                    defaults.setObject(1, row.uuid());
                    defaults.setString(2, row.game());
                    defaults.setString(3, row.defaultKit());
                    defaults.addBatch();
                }
                defaults.executeBatch();

                for (OwnedKit kit : plan.kits().owned()) {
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
                for (ActiveCosmetic cosmetic : plan.cosmetics().active()) {
                    active.setObject(1, cosmetic.uuid());
                    active.setString(2, cosmetic.type().name());
                    active.setString(3, cosmetic.name());
                    active.addBatch();
                }
                active.executeBatch();

                for (OwnedCosmeticRow cosmetic : plan.cosmetics().owned()) {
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
                for (List<UUID> pair : plan.friends().friendships()) {
                    friendships.setObject(1, pair.get(0));
                    friendships.setObject(2, pair.get(1));
                    friendships.setObject(3, pair.get(0));
                    friendships.setObject(4, pair.get(1));
                    friendships.addBatch();
                }
                friendships.executeBatch();

                for (List<UUID> request : plan.friends().requests()) {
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
                for (PunishmentRow row : plan.punishments()) {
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
                for (LogData log : plan.logs()) {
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
                for (Map.Entry<String, List<String>> entry : plan.messages().entrySet()) {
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
