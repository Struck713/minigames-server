package com.noah.mg.database;

import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/** Messages are keyed by their type name, e.g. "motd". */
public class MessageRepository {

    private final DataSource dataSource;

    public MessageRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** @return the stored messages for the type, or an empty list. Never {@code null}. */
    public List<String> findAll(String type) {
        return Db.read(this.dataSource, connection -> {
            List<String> messages = new ArrayList<>();
            try (var statement = connection.prepareStatement(
                    "SELECT text FROM messages WHERE type = ? ORDER BY id")) {
                statement.setString(1, type);
                try (var rs = statement.executeQuery()) {
                    while (rs.next()) messages.add(rs.getString(1));
                }
            }
            return messages;
        });
    }

    public void add(String type, String message) {
        Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement(
                    "INSERT INTO messages (type, text) VALUES (?, ?) ON CONFLICT DO NOTHING")) {
                statement.setString(1, type);
                statement.setString(2, message);
                statement.executeUpdate();
            }
            return null;
        });
    }

    public void remove(String type, String message) {
        Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement(
                    "DELETE FROM messages WHERE type = ? AND text = ?")) {
                statement.setString(1, type);
                statement.setString(2, message);
                statement.executeUpdate();
            }
            return null;
        });
    }

}
