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

    private static final String UPSERT_REWARDS = """
            INSERT INTO player_reward_stats (player, next_daily, last_daily, streak) VALUES (?, ?, ?, ?)
            ON CONFLICT (player) DO UPDATE SET next_daily = EXCLUDED.next_daily,
                last_daily = EXCLUDED.last_daily, streak = EXCLUDED.streak
            """;

    private final DataSource dataSource;

    public StatisticsRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public TimeStatistics findTime(UUID uuid) {
        TimeStatistics stored = Db.queryFirst(this.dataSource, "SELECT online, last FROM player_time_stats WHERE player = ?",
                row -> new TimeStatistics(row.getLong("online"), row.getLong("last")), uuid);
        return stored == null ? new TimeStatistics(0, 0) : stored;
    }

    public void saveTime(UUID uuid, TimeStatistics stats) {
        Db.execute(this.dataSource, """
                INSERT INTO player_time_stats (player, online, last) VALUES (?, ?, ?)
                ON CONFLICT (player) DO UPDATE SET online = EXCLUDED.online, last = EXCLUDED.last
                """, uuid, stats.getOnline(), stats.getLast());
    }

    public RewardsStatistics findRewards(UUID uuid) {
        RewardsStatistics stored = Db.queryFirst(this.dataSource,
                "SELECT next_daily, last_daily, streak FROM player_reward_stats WHERE player = ?",
                row -> new RewardsStatistics(row.getLong("next_daily"), row.getLong("last_daily"), row.getInt("streak")), uuid);
        return stored == null ? new RewardsStatistics(0, 0, 0) : stored;
    }

    public void saveRewards(UUID uuid, RewardsStatistics stats) {
        Db.execute(this.dataSource, UPSERT_REWARDS, uuid,
                stats.getNextDailyReward(), stats.getLastDailyReward(), stats.getStreakDailyReward());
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
            int recorded = Db.execute(connection, UPSERT_REWARDS + "WHERE player_reward_stats.next_daily <= EXCLUDED.last_daily",
                    uuid, claimed.getNextDailyReward(), claimed.getLastDailyReward(), claimed.getStreakDailyReward());
            if (recorded == 0) return false;

            Db.execute(connection, "UPDATE players SET coins = ? + ? WHERE uuid = ?", balance, coins, uuid);
            return true;
        });
    }

    public GameStatistics findGame(UUID uuid, String game) {
        GameStatistics stored = Db.queryFirst(this.dataSource,
                "SELECT played, won FROM player_game_stats WHERE player = ? AND game = ?",
                row -> new GameStatistics(row.getInt("played"), row.getInt("won")), uuid, game);
        return stored == null ? new GameStatistics(0, 0) : stored;
    }

    /** @return a mutable map of game name to stats, for games that have stats stored. */
    public Map<String, GameStatistics> findGames(UUID uuid) {
        Map<String, GameStatistics> games = new HashMap<>();
        Db.query(this.dataSource, "SELECT game, played, won FROM player_game_stats WHERE player = ?",
                row -> Map.entry(row.getString("game"), new GameStatistics(row.getInt("played"), row.getInt("won"))), uuid)
                .forEach(entry -> games.put(entry.getKey(), entry.getValue()));
        return games;
    }

    /** Adds one played game (and a win if {@code won}) for the given game. */
    public void recordResult(UUID uuid, String game, boolean won) {
        Db.execute(this.dataSource, """
                INSERT INTO player_game_stats (player, game, played, won) VALUES (?, ?, 1, ?)
                ON CONFLICT (player, game) DO UPDATE SET
                    played = player_game_stats.played + 1,
                    won = player_game_stats.won + EXCLUDED.won
                """, uuid, game, won ? 1 : 0);
    }

}
