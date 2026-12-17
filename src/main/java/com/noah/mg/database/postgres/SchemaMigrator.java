package com.noah.mg.database.postgres;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Applies the numbered SQL files under {@code db/} on the classpath, in order.
 * Each file runs in one transaction together with its version record, and an
 * advisory lock stops two servers from migrating at the same time.
 *
 * <p>Append new files to {@link #MIGRATIONS}. Never edit one that has been applied.
 */
public final class SchemaMigrator {

    static final List<String> MIGRATIONS = List.of(
            "001_initial.sql"
    );

    private static final long LOCK_KEY = 0x6d696e69676d73L;

    private SchemaMigrator() { }

    public static void migrate(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                migrate(connection);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static void migrate(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Take the lock before touching schema_version. Two servers starting together
            // would otherwise race on CREATE TABLE IF NOT EXISTS, which is not safe concurrently.
            statement.execute("SELECT pg_advisory_xact_lock(" + LOCK_KEY + ")");
            statement.execute("CREATE TABLE IF NOT EXISTS schema_version ("
                    + "version integer PRIMARY KEY, applied_at timestamptz NOT NULL DEFAULT now())");
        }

        int current;
        try (Statement statement = connection.createStatement();
             var rs = statement.executeQuery("SELECT COALESCE(MAX(version), 0) FROM schema_version")) {
            rs.next();
            current = rs.getInt(1);
        }

        for (int i = current; i < MIGRATIONS.size(); i++) {
            int version = i + 1;
            try (Statement statement = connection.createStatement()) {
                statement.execute(read(MIGRATIONS.get(i)));
                statement.execute("INSERT INTO schema_version (version) VALUES (" + version + ")");
            }
        }
    }

    private static String read(String name) throws SQLException {
        try (InputStream in = SchemaMigrator.class.getClassLoader().getResourceAsStream("db/" + name)) {
            if (in == null) throw new SQLException("Missing migration resource db/" + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SQLException("Could not read migration db/" + name, e);
        }
    }

}
