package com.noah.mg.database;

import java.util.UUID;
import javax.sql.DataSource;

public class NameRepository {

    private final DataSource dataSource;

    public NameRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** @return the current name, or {@code null} if the UUID is unknown. */
    public String findName(UUID uuid) {
        return Db.queryFirst(this.dataSource, "SELECT name FROM players WHERE uuid = ?", row -> row.getString("name"), uuid);
    }

    /** @return the UUID for an exact name match, or {@code null}. */
    public UUID findUuid(String name) {
        return Db.queryFirst(this.dataSource, "SELECT uuid FROM players WHERE name = ? LIMIT 1",
                row -> row.getObject("uuid", UUID.class), name);
    }

    public void insert(UUID uuid, String name) {
        Db.execute(this.dataSource, """
                INSERT INTO players (uuid, name) VALUES (?, ?)
                ON CONFLICT (uuid) DO UPDATE SET name = EXCLUDED.name
                """, uuid, name);
    }

    /** Moves {@code previousName} into the history and sets {@code newName} as current. */
    public void rename(UUID uuid, String previousName, String newName) {
        Db.write(this.dataSource, connection -> {
            Db.execute(connection, "INSERT INTO player_previous_names (player, name) VALUES (?, ?)", uuid, previousName);
            Db.execute(connection, "UPDATE players SET name = ? WHERE uuid = ?", newName, uuid);
            return null;
        });
    }

}
