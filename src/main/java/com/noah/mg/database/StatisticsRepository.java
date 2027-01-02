package com.noah.mg.database;

import com.noah.mg.player.statistics.StatisticsManager.GameStatistics;
import com.noah.mg.player.statistics.StatisticsManager.RewardsStatistics;
import com.noah.mg.player.statistics.StatisticsManager.TimeStatistics;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;

/** Reads always return a value; missing statistics come back zeroed. */
public class StatisticsRepository {

    private final DataSource dataSource;

    public StatisticsRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public TimeStatistics findTime(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement(
                    "SELECT online, last FROM player_time_stats WHERE player = ?")) {
                statement.setObject(1, uuid);
                try (var rs = statement.executeQuery()) {
                    if (!rs.next()) return new TimeStatistics(0, 0);
                    return new TimeStatistics(rs.getLong("online"), rs.getLong("last"));
                }
            }
        });
    }

    public void saveTime(UUID uuid, TimeStatistics stats) {
        Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement("""
                    INSERT INTO player_time_stats (player, online, last) VALUES (?, ?, ?)
                    ON CONFLICT (player) DO UPDATE SET online = EXCLUDED.online, last = EXCLUDED.last
                    """)) {
                statement.setObject(1, uuid);
                statement.setLong(2, stats.getOnline());
                statement.setLong(3, stats.getLast());
                statement.executeUpdate();
            }
            return null;
        });
    }

    public RewardsStatistics findRewards(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement(
                    "SELECT next_daily, last_daily, streak FROM player_reward_stats WHERE player = ?")) {
                statement.setObject(1, uuid);
                try (var rs = statement.executeQuery()) {
                    if (!rs.next()) return new RewardsStatistics(0, 0, 0);
                    return new RewardsStatistics(rs.getLong("next_daily"), rs.getLong("last_daily"), rs.getInt("streak"));
                }
            }
        });
    }

    public void saveRewards(UUID uuid, RewardsStatistics stats) {
        Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement("""
                    INSERT INTO player_reward_stats (player, next_daily, last_daily, streak) VALUES (?, ?, ?, ?)
                    ON CONFLICT (player) DO UPDATE SET next_daily = EXCLUDED.next_daily,
                        last_daily = EXCLUDED.last_daily, streak = EXCLUDED.streak
                    """)) {
                statement.setObject(1, uuid);
                statement.setLong(2, stats.getNextDailyReward());
                statement.setLong(3, stats.getLastDailyReward());
                statement.setInt(4, stats.getStreakDailyReward());
                statement.executeUpdate();
            }
            return null;
        });
    }

    /**
     * Records a claim and adds its coins in one transaction.
     *
     * @param claimed the statistics after the claim; its last daily reward is the time of the claim.
     * @param balance the player's current balance. The stored one can be behind it, so it is replaced.
     * @return {@code false}, changing nothing, if the reward was not due yet.
     */
    public boolean claimDailyReward(UUID uuid, RewardsStatistics claimed, int balance, int coins) {
        return Db.write(this.dataSource, connection -> {
            try (var claim = connection.prepareStatement("""
                    INSERT INTO player_reward_stats (player, next_daily, last_daily, streak) VALUES (?, ?, ?, ?)
                    ON CONFLICT (player) DO UPDATE SET next_daily = EXCLUDED.next_daily,
                        last_daily = EXCLUDED.last_daily, streak = EXCLUDED.streak
                    WHERE player_reward_stats.next_daily <= EXCLUDED.last_daily
                    """);
                 var pay = connection.prepareStatement("UPDATE players SET coins = ? + ? WHERE uuid = ?")) {
                claim.setObject(1, uuid);
                claim.setLong(2, claimed.getNextDailyReward());
                claim.setLong(3, claimed.getLastDailyReward());
                claim.setInt(4, claimed.getStreakDailyReward());
                if (claim.executeUpdate() == 0) return false;

                pay.setInt(1, balance);
                pay.setInt(2, coins);
                pay.setObject(3, uuid);
                pay.executeUpdate();
                return true;
            }
        });
    }

    public GameStatistics findGame(UUID uuid, String game) {
        return Db.read(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement(
                    "SELECT played, won FROM player_game_stats WHERE player = ? AND game = ?")) {
                statement.setObject(1, uuid);
                statement.setString(2, game);
                try (var rs = statement.executeQuery()) {
                    if (!rs.next()) return new GameStatistics(0, 0);
                    return new GameStatistics(rs.getInt("played"), rs.getInt("won"));
                }
            }
        });
    }

    /** @return a mutable map of game name to stats, for games that have stats stored. */
    public Map<String, GameStatistics> findGames(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            Map<String, GameStatistics> stats = new HashMap<>();
            try (var statement = connection.prepareStatement(
                    "SELECT game, played, won FROM player_game_stats WHERE player = ?")) {
                statement.setObject(1, uuid);
                try (var rs = statement.executeQuery()) {
                    while (rs.next()) {
                        stats.put(rs.getString("game"), new GameStatistics(rs.getInt("played"), rs.getInt("won")));
                    }
                }
            }
            return stats;
        });
    }

    /** Adds one played game (and a win if {@code won}) for the given game. */
    public void recordResult(UUID uuid, String game, boolean won) {
        Db.write(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement("""
                    INSERT INTO player_game_stats (player, game, played, won) VALUES (?, ?, 1, ?)
                    ON CONFLICT (player, game) DO UPDATE SET
                        played = player_game_stats.played + 1,
                        won = player_game_stats.won + EXCLUDED.won
                    """)) {
                statement.setObject(1, uuid);
                statement.setString(2, game);
                statement.setInt(3, won ? 1 : 0);
                statement.executeUpdate();
            }
            return null;
        });
    }

}
