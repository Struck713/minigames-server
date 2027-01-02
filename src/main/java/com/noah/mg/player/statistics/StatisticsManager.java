package com.noah.mg.player.statistics;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.Pending;
import com.noah.mg.database.StatisticsRepository;
import com.noah.mg.game.GameItems;
import com.noah.mg.player.CoinTransactions;
import com.noah.mg.player.SlimePlayer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@AllArgsConstructor
public class StatisticsManager {

    @Getter
    @AllArgsConstructor
    public static class GameStatistics {

        private int played;
        private int won;

        public void add(boolean won) {
            if (won) this.won++;
            this.played++;
        }

        public int getLosses() {
            return this.played - this.won;
        }

        public double getWinPercentage() {
            if (this.played == 0) return 0;
            return (this.won / (double)(this.played)) * 100D;
        }

        public double getLosePercentage() {
            if (this.played == 0) return 0;
            return 100D - this.getWinPercentage();
        }

    }

    @AllArgsConstructor
    @Getter
    public static class RewardsStatistics {

        private static final long DAY_IN_MILLIS = 86400000L;

        private long nextDailyReward;
        private long lastDailyReward;
        private int streakDailyReward;

        public boolean canGetDailyReward() {
            return this.nextDailyReward <= System.currentTimeMillis();
        }

        public void setNextDailyReward() {
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastDailyReward <= (2 * DAY_IN_MILLIS) || this.lastDailyReward == 0) this.streakDailyReward++;
            else this.streakDailyReward = 0;

            this.lastDailyReward = currentTime;
            this.nextDailyReward = currentTime + DAY_IN_MILLIS;
        }

    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class TimeStatistics {

        private long online;
        private long last;

        public void compute() {
            this.online = this.getCurrentOnline();
            this.last = System.currentTimeMillis();
        }

        public long getCurrentOnline() {
            return this.online + (System.currentTimeMillis() - this.last);
        }

    }

    private StatisticsRepository repository;
    private CoinTransactions transactions;
    private DatabaseExecutor database;

    public void addGameStatistic(SlimePlayer player, String gameName, boolean won) {
        UUID uuid = player.getUUID();
        this.database.write("record a " + gameName + " result for " + uuid,
                () -> this.repository.recordResult(uuid, gameName, won));
    }

    public void saveTimeStatistics(UUID uuid, TimeStatistics statistics) {
        // Copied now: the database thread must not see later changes.
        TimeStatistics stored = new TimeStatistics(statistics.getOnline(), statistics.getLast());
        this.database.write("save the online time of " + uuid, () -> this.repository.saveTime(uuid, stored));
    }

    /** The player gets the coins at once, and loses them again if the claim does not go through. */
    public void claimDailyReward(SlimePlayer player, RewardsStatistics current, int coins,
                                 Runnable claimed, Runnable refused) {
        RewardsStatistics next = new RewardsStatistics(
                current.getNextDailyReward(), current.getLastDailyReward(), current.getStreakDailyReward());
        next.setNextDailyReward();

        UUID uuid = player.getUUID();
        this.transactions.run("claim the daily reward of " + uuid, player, coins,
                balance -> this.repository.claimDailyReward(uuid, next, balance, coins), claimed, refused);
    }

    public Pending<GameStatistics> findGameStatistics(UUID uuid, String gameName) {
        return this.database.prepare("load the " + gameName + " statistics of " + uuid,
                () -> this.repository.findGame(uuid, gameName));
    }

    /** Every game is listed, including those that were never played. */
    public Pending<List<Pair<String, GameStatistics>>> findAllGameStatistics(UUID uuid) {
        return this.database.prepare("load the game statistics of " + uuid, () -> {
            Map<String, GameStatistics> games = this.repository.findGames(uuid);
            return Arrays.stream(GameItems.values())
                    .map(GameItems::getName)
                    .map(name -> Pair.of(name, games.getOrDefault(name, new GameStatistics(0, 0))))
                    .toList();
        });
    }

    public Pending<TimeStatistics> findTimeStatistics(UUID uuid) {
        return this.database.prepare("load the online time of " + uuid, () -> this.repository.findTime(uuid));
    }

    public Pending<RewardsStatistics> findRewardsStatistics(UUID uuid) {
        return this.database.prepare("load the rewards of " + uuid, () -> this.repository.findRewards(uuid));
    }

}
