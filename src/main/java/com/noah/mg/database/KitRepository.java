package com.noah.mg.database;

import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

public class KitRepository {

    public record OwnedKits(String defaultKit, List<String> owned) { }

    private static final String INSERT_OWNED =
            "INSERT INTO player_kits (player, game, kit) VALUES (?, ?, ?) ON CONFLICT DO NOTHING";

    private final DataSource dataSource;

    public KitRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** Default kit (may be {@code null}) and owned kit names for one game. Never returns {@code null}. */
    public OwnedKits find(UUID uuid, String game) {
        String defaultKit = Db.queryFirst(this.dataSource, "SELECT kit FROM player_default_kits WHERE player = ? AND game = ?",
                row -> row.getString("kit"), uuid, game);
        List<String> owned = Db.query(this.dataSource, "SELECT kit FROM player_kits WHERE player = ? AND game = ? ORDER BY seq",
                row -> row.getString("kit"), uuid, game);
        return new OwnedKits(defaultKit, owned);
    }

    /**
     * Takes {@code price} coins and adds the kit in one transaction.
     *
     * @param balance the player's current balance. The stored one can be behind it, so it is replaced.
     * @return {@code false}, changing nothing, if the balance is too low or the kit is already owned.
     */
    public boolean purchase(UUID uuid, String game, String kit, int balance, int price) {
        return Db.write(this.dataSource, connection -> {
            int charged = Db.execute(connection, "UPDATE players SET coins = ? - ? WHERE uuid = ? AND ? >= ?",
                    balance, price, uuid, balance, price);
            if (charged == 0) return false;

            if (Db.execute(connection, INSERT_OWNED, uuid, game, kit) == 0) {
                connection.rollback(); // already owned, so undo the charge
                return false;
            }
            return true;
        });
    }

    public void addOwned(UUID uuid, String game, String kit) {
        Db.execute(this.dataSource, INSERT_OWNED, uuid, game, kit);
    }

}
