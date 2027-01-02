package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.ParkourRepository;

import javax.sql.DataSource;
import java.util.UUID;

class PostgresParkourRepository implements ParkourRepository {

    private final DataSource dataSource;

    PostgresParkourRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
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
