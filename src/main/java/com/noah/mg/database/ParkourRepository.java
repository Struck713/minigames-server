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
        return Db.execute(this.dataSource, "INSERT INTO parkour_completions (player, course) VALUES (?, ?) ON CONFLICT DO NOTHING",
                uuid, course) == 1;
    }

}
