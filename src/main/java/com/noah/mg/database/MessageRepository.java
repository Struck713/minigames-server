package com.noah.mg.database;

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
        return Db.query(this.dataSource, "SELECT text FROM messages WHERE type = ? ORDER BY id",
                row -> row.getString("text"), type);
    }

    public void add(String type, String message) {
        Db.execute(this.dataSource, "INSERT INTO messages (type, text) VALUES (?, ?) ON CONFLICT DO NOTHING", type, message);
    }

    public void remove(String type, String message) {
        Db.execute(this.dataSource, "DELETE FROM messages WHERE type = ? AND text = ?", type, message);
    }

}
