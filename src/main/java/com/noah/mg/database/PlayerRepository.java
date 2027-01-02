package com.noah.mg.database;

import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import javax.sql.DataSource;

public class PlayerRepository {

    private final DataSource dataSource;

    public PlayerRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** @return the stored player, or {@code null} if none exists. */
    public SlimePlayer find(UUID uuid) {
        return Db.queryFirst(this.dataSource, "SELECT rank, coins, crates, level, exp FROM players WHERE uuid = ?",
                row -> SlimePlayer.restore(
                        uuid,
                        SlimeRank.valueOf(row.getString("rank")),
                        row.getInt("coins"),
                        row.getInt("crates"),
                        row.getInt("level"),
                        row.getInt("exp")
                ), uuid);
    }

    public void save(SlimePlayer player) {
        Db.execute(this.dataSource, """
                INSERT INTO players (uuid, rank, coins, crates, level, exp)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (uuid) DO UPDATE SET
                    rank = EXCLUDED.rank, coins = EXCLUDED.coins, crates = EXCLUDED.crates,
                    level = EXCLUDED.level, exp = EXCLUDED.exp
                """,
                player.getUUID(), player.getRank().name(), player.getCoins(), player.getCrates(),
                player.getLevels().getLevel(), player.getLevels().getExp());
    }

    /** Adds to the stored balance; negative takes away. For a player who is no longer in memory. */
    public void addCoins(UUID uuid, int coins) {
        Db.execute(this.dataSource, "UPDATE players SET coins = coins + ? WHERE uuid = ?", coins, uuid);
    }

    /**
     * Creates the player row if it is missing. Only for writes that must not fail on an unknown
     * player; everywhere else the foreign key on players(uuid) should reject them. Takes the
     * caller's connection so that it runs inside the caller's transaction.
     */
    void ensureExists(Connection connection, UUID uuid) throws SQLException {
        Db.execute(connection, "INSERT INTO players (uuid) VALUES (?) ON CONFLICT (uuid) DO NOTHING", uuid);
    }

}
