package com.noah.mg.database;

import com.noah.mg.player.SlimePlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

/**
 * Base for the repository tests: gives each test a store in an empty database of its own.
 * The container is static, so the whole test run starts PostgreSQL once.
 */
abstract class RepositoryTest {

    private static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer(DockerImageName.parse("postgres:16"));

    static {
        POSTGRES.start();
    }

    protected DataStore store;

    @BeforeEach
    void open() {
        this.store = newStore();
    }

    @AfterEach
    void close() {
        this.store.close();
    }

    /** A store in a database of its own, migrated and empty. */
    private static DataStore newStore() {
        String databaseName = "test_" + UUID.randomUUID().toString().replace("-", "");
        try (var connection = DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE " + databaseName);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }

        String url = "jdbc:postgresql://" + POSTGRES.getHost() + ":" + POSTGRES.getMappedPort(5432) + "/" + databaseName;
        try {
            return DataStore.open(url, POSTGRES.getUsername(), POSTGRES.getPassword());
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The UUID of a player that is not stored. */
    protected static UUID uuid() {
        return UUID.randomUUID();
    }

    /** Stores a new player, as joining the server does, and returns their UUID. */
    protected UUID storedPlayer() {
        UUID uuid = uuid();
        this.store.players().save(new SlimePlayer(uuid));
        return uuid;
    }

}
