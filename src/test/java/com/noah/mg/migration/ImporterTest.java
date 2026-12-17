package com.noah.mg.migration;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ImporterTest {

    private static final MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16");

    static {
        MONGO.start();
        POSTGRES.start();
    }

    private static final UUID ALICE = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID BOB = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    private static final UUID CAROL = UUID.fromString("00000000-0000-0000-0000-00000000000c"); // only in a request
    private static final UUID DAN = UUID.fromString("00000000-0000-0000-0000-0000000000d0");
    private static final UUID ERIN = UUID.fromString("00000000-0000-0000-0000-0000000000e0"); // only in a one-sided friendship
    private static final UUID ADMIN = UUID.fromString("00000000-0000-0000-0000-0000000000ff");

    // ---- seeding ----

    /** Fresh Mongo database holding the seed data, with the given date text for Alice's ban. */
    private static String seed(String banIssued) {
        String name = "legacy_" + UUID.randomUUID().toString().replace("-", "");
        try (MongoClient client = MongoClients.create(MONGO.getConnectionString())) {
            MongoDatabase db = client.getDatabase(name);
            db.getCollection("players").insertMany(List.of(
                    new Document("uuid", ALICE.toString()).append("rank", "MOD").append("coins", 10)
                            .append("crates", 2).append("levels", new Document("exp", 5).append("level", 3)),
                    new Document("uuid", BOB.toString()).append("rank", "MEMBER").append("coins", 0)
            ));
            db.getCollection("names").insertMany(List.of(
                    new Document("uuid", ALICE.toString()).append("name", "Steve").append("previous", List.of("Old")),
                    new Document("uuid", BOB.toString()).append("name", "Alex").append("previous", List.of())
            ));
            db.getCollection("statistics").insertOne(new Document("uuid", ALICE.toString())
                    .append("time", new Document("online", 5000L).append("last", 123L))
                    .append("rewards", new Document("nextDailyReward", 1L).append("lastDailyReward", 2L).append("streakDailyReward", 3))
                    .append("game", new Document("zombies", new Document("played", 2).append("won", 1))));
            db.getCollection("kits").insertOne(new Document("uuid", ALICE.toString())
                    .append("zombies", new Document("default", "Soldier").append("own", List.of("Soldier", "Soldier", "Medic"))));
            db.getCollection("cosmetics").insertOne(new Document("uuid", ALICE.toString())
                    .append("active", new Document("hat", "Crown"))
                    .append("all", List.of(new Document("name", "Crown").append("type", "HAT"),
                            new Document("name", "Crown").append("type", "HAT"))));
            db.getCollection("friends").insertMany(List.of(
                    // Alice and Bob are mutual, Carol has asked Alice, and Bob's request to Alice is already a friendship.
                    new Document("uuid", ALICE.toString())
                            .append("friends", List.of(BOB.toString()))
                            .append("requests", List.of(CAROL.toString()))
                            .append("sentRequests", List.of()),
                    new Document("uuid", BOB.toString())
                            .append("friends", List.of(ALICE.toString()))
                            .append("requests", List.of())
                            .append("sentRequests", List.of(ALICE.toString())),
                    // Dan lists Erin, but Erin never recorded it.
                    new Document("uuid", DAN.toString())
                            .append("friends", List.of(ERIN.toString()))
                            .append("requests", List.of())
                            .append("sentRequests", List.of())
            ));
            db.getCollection("punishments").insertOne(new Document("uuid", ALICE.toString())
                    .append("ban", new Document("issuerUUID", ADMIN.toString()).append("issuerName", "Admin")
                            .append("punishmentType", "BAN").append("reason", "hacking").append("issued", banIssued))
                    .append("warnings", List.of(new Document("issuerUUID", ADMIN.toString()).append("issuerName", "Admin")
                            .append("punishmentType", "WARNING").append("reason", "rude")
                            .append("issued", "Dec 1, 2026 9:00:00 AM"))));
            db.getCollection("logs").insertOne(new Document("uuid", ALICE.toString())
                    .append("date", new Date()).append("message", "hello").append("flags", List.of("STATUS")));
            db.getCollection("messages").insertMany(List.of(
                    new Document("type", "motd").append("items", List.of("Welcome", "Welcome")),
                    new Document("type", "changelog").append("items", List.of())
            ));
        }
        return name;
    }

    private static String newPostgresDatabase() {
        String name = "import_" + UUID.randomUUID().toString().replace("-", "");
        try (Connection connection = DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE " + name);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return "jdbc:postgresql://" + POSTGRES.getHost() + ":" + POSTGRES.getMappedPort(5432) + "/" + name;
    }

    private static ImportOptions options(String mongoDatabase, String postgresUrl, boolean dryRun) {
        return new ImportOptions(MONGO.getConnectionString(), mongoDatabase, postgresUrl,
                POSTGRES.getUsername(), POSTGRES.getPassword(), ZoneId.of("UTC"), dryRun);
    }

    private static long count(String postgresUrl, String sql, Object... params) throws Exception {
        try (Connection connection = DriverManager.getConnection(postgresUrl, POSTGRES.getUsername(), POSTGRES.getPassword());
             var statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) statement.setObject(i + 1, params[i]);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    // ---- tests ----

    @Test
    void importsCleanedDataAndCompletesFriendships() throws Exception {
        String mongo = seed("Dec 16, 2026, 11:39:45\u202fPM");
        String pg = newPostgresDatabase();

        ImportReport report = Importer.run(options(mongo, pg, false));

        assertFalse(report.hasRejections(), report::render);
        // Alice, Bob, Carol (from a request), Dan and Erin (Erin only as a friend of Dan).
        assertEquals(5, count(pg, "SELECT count(*) FROM players"));
        assertEquals("Steve", str(pg, "SELECT name FROM players WHERE uuid = ?", ALICE));
        assertEquals("Old", str(pg, "SELECT name FROM player_previous_names WHERE player = ?", ALICE));
        assertEquals("MOD", str(pg, "SELECT rank FROM players WHERE uuid = ?", ALICE));

        assertEquals(2, count(pg, "SELECT count(*) FROM player_kits WHERE player = ? AND game = 'zombies'", ALICE),
                "duplicate owned kit should be merged");
        assertEquals("Soldier", str(pg, "SELECT kit FROM player_default_kits WHERE player = ?", ALICE));
        assertEquals(1, count(pg, "SELECT count(*) FROM player_cosmetics WHERE player = ?", ALICE),
                "duplicate owned cosmetic should be merged");
        assertEquals(2, count(pg, "SELECT played FROM player_game_stats WHERE player = ? AND game = 'zombies'", ALICE));

        assertEquals(2, count(pg, "SELECT count(*) FROM friendships"), "Alice-Bob and Dan-Erin are one row each");
        assertEquals(1, count(pg, "SELECT count(*) FROM friendships WHERE player_a = ? AND player_b = ?",
                ALICE.compareTo(BOB) < 0 ? ALICE : BOB, ALICE.compareTo(BOB) < 0 ? BOB : ALICE));
        assertEquals(1, count(pg, "SELECT count(*) FROM friendships WHERE player_a = LEAST(?::uuid, ?::uuid)", DAN, ERIN),
                "one-sided Dan-Erin friendship was completed");
        assertEquals(1, count(pg, "SELECT count(*) FROM friend_requests WHERE sender = ? AND target = ?", CAROL, ALICE));
        assertEquals(1, count(pg, "SELECT count(*) FROM friend_requests"),
                "Bob's request to Alice is dropped because they are friends; Carol's request is kept");

        assertEquals(1, count(pg, "SELECT count(*) FROM punishments WHERE player = ? AND type = 'BAN'", ALICE));
        assertEquals(1, count(pg, "SELECT count(*) FROM punishments WHERE player = ? AND type = 'WARNING'", ALICE));
        assertEquals(1, count(pg, "SELECT count(*) FROM logs WHERE player = ?", ALICE));
        assertEquals(1, count(pg, "SELECT count(*) FROM messages WHERE type = 'motd'"), "duplicate message merged");
        assertTrue(report.render().contains("placeholder"), "placeholder players are reported");
    }

    @Test
    void dryRunRollsBackEverything() throws Exception {
        String mongo = seed("Dec 16, 2026, 11:39:45 PM");
        String pg = newPostgresDatabase();

        ImportReport report = Importer.run(options(mongo, pg, true));

        assertFalse(report.hasRejections(), report::render);
        assertEquals(0, count(pg, "SELECT count(*) FROM players"));
    }

    @Test
    void refusesToRunIntoANonEmptyDatabase() throws Exception {
        String mongo = seed("Dec 16, 2026, 11:39:45 PM");
        String pg = newPostgresDatabase();
        Importer.run(options(mongo, pg, false));
        long before = count(pg, "SELECT count(*) FROM players");

        ImportReport report = Importer.run(options(mongo, pg, false));

        assertTrue(report.hasRejections());
        assertTrue(report.render().contains("already has rows"));
        assertEquals(before, count(pg, "SELECT count(*) FROM players"));
    }

    @Test
    void stopsWithAListWhenADateIsUnreadable() throws Exception {
        String mongo = seed("sometime last tuesday");
        String pg = newPostgresDatabase();

        ImportReport report = Importer.run(options(mongo, pg, false));

        assertTrue(report.hasRejections());
        assertTrue(report.rejections().stream().anyMatch(r -> r.contains("unreadable date \"sometime last tuesday\"")),
                () -> report.render());
    }

    @Test
    void readsBothLegacyDateLayouts() {
        ZoneId zone = ZoneId.of("Europe/London");
        Date java8 = PunishmentDates.parse("Dec 16, 2026 11:39:45 PM", zone);
        Date newer = PunishmentDates.parse("Dec 16, 2026, 11:39:45\u202fPM", zone);
        assertEquals(java8, newer);
        assertEquals(new Date(java8.getTime()), PunishmentDates.parse(java8, zone), "Date values pass through");
        assertNull(PunishmentDates.parse(null, zone));
        assertThrows(IllegalArgumentException.class, () -> PunishmentDates.parse("16/12/2026", zone));
    }

    private static String str(String url, String sql, Object param) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, POSTGRES.getUsername(), POSTGRES.getPassword());
             var statement = connection.prepareStatement(sql)) {
            statement.setObject(1, param);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        }
    }

}
