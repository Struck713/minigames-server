package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.KitRepository;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.UUID;

class PostgresKitRepository implements KitRepository {

    private final DataSource dataSource;
    private final PostgresPlayerRepository playersRepository;

    PostgresKitRepository(DataSource dataSource, PostgresPlayerRepository playersRepository) {
        this.dataSource = dataSource;
        this.playersRepository = playersRepository;
    }

    @Override
    public OwnedKits find(UUID uuid, String game) {
        return Db.read(this.dataSource, connection -> {
            String defaultKit = null;
            try (var statement = connection.prepareStatement(
                    "SELECT kit FROM player_default_kits WHERE player = ? AND game = ?")) {
                statement.setObject(1, uuid);
                statement.setString(2, game);
                try (var rs = statement.executeQuery()) {
                    if (rs.next()) defaultKit = rs.getString(1);
                }
            }

            var owned = new ArrayList<String>();
            try (var statement = connection.prepareStatement(
                    "SELECT kit FROM player_kits WHERE player = ? AND game = ? ORDER BY seq")) {
                statement.setObject(1, uuid);
                statement.setString(2, game);
                try (var rs = statement.executeQuery()) {
                    while (rs.next()) owned.add(rs.getString(1));
                }
            }
            return new OwnedKits(defaultKit, owned);
        });
    }

    @Override
    public void addOwned(UUID uuid, String game, String kit) {
        Db.write(this.dataSource, connection -> {
            this.playersRepository.ensureExists(connection, uuid);
            try (var statement = connection.prepareStatement(
                    "INSERT INTO player_kits (player, game, kit) VALUES (?, ?, ?) ON CONFLICT DO NOTHING")) {
                statement.setObject(1, uuid);
                statement.setString(2, game);
                statement.setString(3, kit);
                statement.executeUpdate();
            }
            return null;
        });
    }

}
