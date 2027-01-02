package com.noah.mg.player;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.repository.StatisticsRepository;
import com.noah.mg.game.GameItems;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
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

    public void addGameStatistic(SlimePlayer player, String gameName, boolean won) {
        UUID uuid = player.getUUID();
        this.transactions.getDatabase().write("record a " + gameName + " result for " + uuid,
                () -> this.repository.recordResult(uuid, gameName, won));
    }

    public void setTimeStatistics(SlimePlayer data, TimeStatistics stats) {
        this.repository.saveTime(data.getUUID(), stats);
    }

    public void setRewardStatistics(SlimePlayer playerData, RewardsStatistics rewardsStats) {
        this.repository.saveRewards(playerData.getUUID(), rewardsStats);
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

    public DatabaseExecutor getDatabase() { return this.transactions.getDatabase(); }

    public GameStatistics getGameStatistic(UUID uuid, String gameName) {
        return this.repository.findGame(uuid, gameName);
    }

    public GameStatistics getGameStatistic(SlimePlayer player, String gameName) {
        return this.getGameStatistic(player.getUUID(), gameName);
    }

    public List<Pair<String, GameStatistics>> getAllGameStatistics(SlimePlayer player) {
        return this.getAllGameStatistics(player.getUUID());
    }

    public List<Pair<String, GameStatistics>> getAllGameStatistics(UUID uuid) {
        Map<String, GameStatistics> games = this.repository.findGames(uuid);

        List<Pair<String, GameStatistics>> list = new ArrayList<>();
        for (GameItems item : GameItems.values()) {
            String name = item.getName();
            list.add(Pair.of(name, games.getOrDefault(name, new GameStatistics(0, 0))));
        }
        return list;
    }

    public TimeStatistics getTimeStatistic(UUID uuid) {
        return this.repository.findTime(uuid);
    }

    public TimeStatistics getTimeStatistic(SlimePlayer player) {
        return this.getTimeStatistic(player.getUUID());
    }

    public RewardsStatistics getRewardStatistic(UUID uuid) {
        return this.repository.findRewards(uuid);
    }

    public RewardsStatistics getRewardStatistic(SlimePlayer player) {
        return this.getRewardStatistic(player.getUUID());
    }

}
