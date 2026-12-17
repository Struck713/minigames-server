package com.noah.mg.database.postgres;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

/** Connection helpers shared by the Postgres repositories. */
final class Db {

    @FunctionalInterface
    interface Work<T> {
        T apply(Connection connection) throws SQLException;
    }

    private Db() { }

    /** Runs a read with auto-commit, on a connection taken from the pool. */
    static <T> T read(DataSource dataSource, Work<T> work) {
        try (Connection connection = dataSource.getConnection()) {
            return work.apply(connection);
        } catch (SQLException e) {
            throw new PostgresException("Database read failed", e);
        }
    }

    /** Runs a write in one transaction: all of it commits, or none of it does. */
    static <T> T write(DataSource dataSource, Work<T> work) {
        try (Connection connection = dataSource.getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            Exception failure = null;
            try {
                T result = work.apply(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                failure = e;
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    // Keep the original failure as the primary cause; the rollback error is secondary.
                    e.addSuppressed(rollbackFailure);
                }
                throw e;
            } finally {
                try {
                    connection.setAutoCommit(autoCommit);
                } catch (SQLException resetFailure) {
                    // On a broken connection the reset fails too; it must not replace the error that broke it.
                    if (failure == null) throw resetFailure;
                    failure.addSuppressed(resetFailure);
                }
            }
        } catch (SQLException e) {
            throw new PostgresException("Database write failed", e);
        }
    }

    /**
     * Creates the player row if it is missing. Child rows reference players(uuid),
     * so every write that targets a player goes through here first.
     */
    static void ensurePlayer(Connection connection, UUID uuid) throws SQLException {
        try (var statement = connection.prepareStatement(
                "INSERT INTO players (uuid) VALUES (?) ON CONFLICT (uuid) DO NOTHING")) {
            statement.setObject(1, uuid);
            statement.executeUpdate();
        }
    }

    static boolean playerExists(Connection connection, UUID uuid) throws SQLException {
        try (var statement = connection.prepareStatement("SELECT 1 FROM players WHERE uuid = ?")) {
            statement.setObject(1, uuid);
            try (var rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

}
