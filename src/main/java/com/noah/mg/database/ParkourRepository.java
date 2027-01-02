package com.noah.mg.database;

import java.util.UUID;
import javax.sql.DataSource;

public class ParkourRepository {

    private final DataSource dataSource;

    public ParkourRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Records that the player has completed the course. Safe to call concurrently.
     *
     * @return true only for the first completion of this course by this player.
     */
    public boolean recordFirstCompletion(UUID uuid, String course) {
        return Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement(
                    "INSERT INTO parkour_completions (player, course) VALUES (?, ?) ON CONFLICT DO NOTHING")) {
                statement.setObject(1, uuid);
                statement.setString(2, course);
                return statement.executeUpdate() == 1;
            }
        });
    }

}
