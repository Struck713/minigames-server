package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.NameRepository;

import javax.sql.DataSource;
import java.util.UUID;

class PostgresNameRepository implements NameRepository {

    private final DataSource dataSource;
    private final PostgresPlayerRepository playersRepository;

    PostgresNameRepository(DataSource dataSource, PostgresPlayerRepository playersRepository) {
        this.dataSource = dataSource;
        this.playersRepository = playersRepository;
    }

    @Override
    public String findName(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement("SELECT name FROM players WHERE uuid = ?")) {
                statement.setObject(1, uuid);
                try (var rs = statement.executeQuery()) {
                    return rs.next() ? rs.getString(1) : null;
                }
            }
        });
    }

    @Override
    public UUID findUuid(String name) {
        return Db.read(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement("SELECT uuid FROM players WHERE name = ? LIMIT 1")) {
                statement.setString(1, name);
                try (var rs = statement.executeQuery()) {
                    return rs.next() ? rs.getObject(1, UUID.class) : null;
                }
            }
        });
    }

    @Override
    public void insert(UUID uuid, String name) {
        Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement("""
                    INSERT INTO players (uuid, name) VALUES (?, ?)
                    ON CONFLICT (uuid) DO UPDATE SET name = EXCLUDED.name
                    """)) {
                statement.setObject(1, uuid);
                statement.setString(2, name);
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void rename(UUID uuid, String previousName, String newName) {
        Db.write(this.dataSource, connection -> {
            this.playersRepository.ensureExists(connection, uuid);
            try (var history = connection.prepareStatement(
                    "INSERT INTO player_previous_names (player, name) VALUES (?, ?)");
                 var update = connection.prepareStatement("UPDATE players SET name = ? WHERE uuid = ?")) {
                history.setObject(1, uuid);
                history.setString(2, previousName);
                history.executeUpdate();

                update.setString(1, newName);
                update.setObject(2, uuid);
                update.executeUpdate();
            }
            return null;
        });
    }

}
