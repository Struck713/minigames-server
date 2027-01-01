package com.noah.mg.database.postgres;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Queries on the parent {@code players} row that several repositories need. They take the caller's
 * connection so they run inside its transaction.
 */
final class PlayerRows {

    private PlayerRows() { }

    /**
     * Creates the player row if it is missing. Child rows reference players(uuid),
     * so every write that targets a player goes through here first.
     */
    static void ensureExists(Connection connection, UUID uuid) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO players (uuid) VALUES (?) ON CONFLICT (uuid) DO NOTHING")) {
            statement.setObject(1, uuid);
            statement.executeUpdate();
        }
    }

    static boolean exists(Connection connection, UUID uuid) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM players WHERE uuid = ?")) {
            statement.setObject(1, uuid);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

}
