package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.PlayerRepository;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

class PostgresPlayerRepository implements PlayerRepository {

    private final DataSource dataSource;

    PostgresPlayerRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public SlimePlayer find(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement(
                    "SELECT rank, coins, crates, level, exp FROM players WHERE uuid = ?")) {
                statement.setObject(1, uuid);
                try (var rs = statement.executeQuery()) {
                    if (!rs.next()) return null;
                    return SlimePlayer.restore(
                            uuid,
                            SlimeRank.valueOf(rs.getString("rank")),
                            rs.getInt("coins"),
                            rs.getInt("crates"),
                            rs.getInt("level"),
                            rs.getInt("exp")
                    );
                }
            }
        });
    }

    @Override
    public void save(SlimePlayer player) {
        Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement("""
                    INSERT INTO players (uuid, rank, coins, crates, level, exp)
                    VALUES (?, ?, ?, ?, ?, ?)
                    ON CONFLICT (uuid) DO UPDATE SET
                        rank = EXCLUDED.rank, coins = EXCLUDED.coins, crates = EXCLUDED.crates,
                        level = EXCLUDED.level, exp = EXCLUDED.exp
                    """)) {
                statement.setObject(1, player.getUUID());
                statement.setString(2, player.getRank().name());
                statement.setInt(3, player.getCoins());
                statement.setInt(4, player.getCrates());
                statement.setInt(5, player.getLevels().getLevel());
                statement.setInt(6, player.getLevels().getExp());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void addCoins(UUID uuid, int coins) {
        Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement("UPDATE players SET coins = coins + ? WHERE uuid = ?")) {
                statement.setInt(1, coins);
                statement.setObject(2, uuid);
                statement.executeUpdate();
            }
            return null;
        });
    }

    /**
     * Creates the player row if it is missing. Only for writes that must not fail on an unknown
     * player; everywhere else the foreign key on players(uuid) should reject them. Takes the
     * caller's connection so that it runs inside the caller's transaction.
     */
    void ensureExists(Connection connection, UUID uuid) throws SQLException {
        try (var statement = connection.prepareStatement(
                "INSERT INTO players (uuid) VALUES (?) ON CONFLICT (uuid) DO NOTHING")) {
            statement.setObject(1, uuid);
            statement.executeUpdate();
        }
    }

}
