package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.KitRepository;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.UUID;

class PostgresKitRepository implements KitRepository {

    private final DataSource dataSource;

    PostgresKitRepository(DataSource dataSource) {
        this.dataSource = dataSource;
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
    public boolean purchase(UUID uuid, String game, String kit, int balance, int price) {
        return Db.write(this.dataSource, connection -> {
            try (var charge = connection.prepareStatement("UPDATE players SET coins = ? - ? WHERE uuid = ? AND ? >= ?");
                 var add = connection.prepareStatement(
                         "INSERT INTO player_kits (player, game, kit) VALUES (?, ?, ?) ON CONFLICT DO NOTHING")) {
                charge.setInt(1, balance);
                charge.setInt(2, price);
                charge.setObject(3, uuid);
                charge.setInt(4, balance);
                charge.setInt(5, price);
                if (charge.executeUpdate() == 0) return false;

                add.setObject(1, uuid);
                add.setString(2, game);
                add.setString(3, kit);
                if (add.executeUpdate() == 0) {
                    connection.rollback(); // already owned, so undo the charge
                    return false;
                }
                return true;
            }
        });
    }

    @Override
    public void addOwned(UUID uuid, String game, String kit) {
        Db.write(this.dataSource, connection -> {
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
