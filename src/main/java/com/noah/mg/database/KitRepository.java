package com.noah.mg.database;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

public class KitRepository {

    public record OwnedKits(String defaultKit, List<String> owned) { }

    private final DataSource dataSource;

    public KitRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** Default kit (may be {@code null}) and owned kit names for one game. Never returns {@code null}. */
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

    /**
     * Takes {@code price} coins and adds the kit in one transaction.
     *
     * @param balance the player's current balance. The stored one can be behind it, so it is replaced.
     * @return {@code false}, changing nothing, if the balance is too low or the kit is already owned.
     */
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
