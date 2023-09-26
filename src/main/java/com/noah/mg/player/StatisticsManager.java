package com.noah.mg.player;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.Database;
import com.noah.mg.database.Serializable;
import com.noah.mg.game.GameItems;
import com.noah.mg.player.SlimePlayer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.tuple.Pair;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class StatisticsManager {

    @Getter
    @AllArgsConstructor
    public static class GameStatistics implements Serializable<GameStatistics> {

        private static final String KEY = "game";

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

        @Override
        public Class<GameStatistics> getType() {
            return GameStatistics.class;
        }

    }

    @AllArgsConstructor
    @Getter
    public static class RewardsStatistics implements Serializable<RewardsStatistics> {

        private static final String KEY = "rewards";

        private static final long DAY_IN_MILLIS = 86400000L;
        private static final long TWO_DAY_IN_MILLIS = 172800000L;

        private long nextDailyReward;
        private long lastDailyReward;
        private int streakDailyReward;

        public boolean canGetDailyReward() {
            return this.nextDailyReward <= System.currentTimeMillis();
        }

        public void setNextDailyReward() {
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastDailyReward >= TWO_DAY_IN_MILLIS || this.lastDailyReward == 0) this.streakDailyReward++;
            else this.streakDailyReward = 0;

            this.lastDailyReward = currentTime;
            this.nextDailyReward = currentTime + DAY_IN_MILLIS;
        }


        @Override
        public Class<RewardsStatistics> getType() {
            return RewardsStatistics.class;
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class TimeStatistics implements Serializable<TimeStatistics> {

        private static final String KEY = "time";

        private long online;
        private long last;

        public void compute() {
            this.online = this.getCurrentOnline();
            this.last = System.currentTimeMillis();
        }

        public long getCurrentOnline() {
            return this.online + (System.currentTimeMillis() - this.last);
        }

        @Override
        public Class<TimeStatistics> getType() {
            return TimeStatistics.class;
        }
    }

    private Database database;

    public void addGameStatistic(SlimePlayer player, String gameName, boolean won) {
        GameStatistics gameData = this.getGameStatistic(player, gameName);
        gameData.add(won);
        this.save(player, GameStatistics.KEY + "." + gameName, gameData);
    }

    public void setTimeStatistics(SlimePlayer data, TimeStatistics stats) {
        this.save(data, TimeStatistics.KEY, stats);
    }

    public void setRewardStatistics(SlimePlayer playerData, RewardsStatistics rewardsStats) {
        this.save(playerData, RewardsStatistics.KEY, rewardsStats);
    }

    public GameStatistics getGameStatistic(UUID uuid, String gameName) {
        Document document = this.load(uuid);
        Document gameData = document.get(GameStatistics.KEY, Document.class);
        if (gameData == null) return new GameStatistics(0, 0);

        Document gameDataDocument = gameData.get(gameName, Document.class);
        return Serializable.from(gameDataDocument, new GameStatistics(0, 0));
    }

    public GameStatistics getGameStatistic(SlimePlayer player, String gameName) {
        return this.getGameStatistic(player.getUUID(), gameName);
    }

    public List<Pair<String, GameStatistics>> getAllGameStatistics(SlimePlayer player) {
        return this.getAllGameStatistics(player.getUUID());
    }

    public List<Pair<String, GameStatistics>> getAllGameStatistics(UUID uuid) {
        Document document = this.load(uuid);
        Document gameData = document.get(GameStatistics.KEY, Document.class);

        List<Pair<String, GameStatistics>> list = new ArrayList<>();
        for (GameItems item : GameItems.values()) {
            String name = item.getName();
            if (gameData == null) {
                list.add(Pair.of(name, new GameStatistics(0, 0)));
            } else {
                GameStatistics stats = Serializable.from(gameData.get(name, Document.class), new GameStatistics(0, 0));
                list.add(Pair.of(name, stats));
            }
        }
        return list;
    }

    public TimeStatistics getTimeStatistic(UUID uuid) {
        Document document = this.load(uuid);
        Document timeStatsDocument = document.get(TimeStatistics.KEY, Document.class);
        return Serializable.from(timeStatsDocument, new TimeStatistics(0, 0));
    }

    public TimeStatistics getTimeStatistic(SlimePlayer player) {
        return this.getTimeStatistic(player.getUUID());
    }

    public RewardsStatistics getRewardStatistic(UUID uuid) {
        Document document = this.load(uuid);
        Document rewardsStatsDocument = document.get(RewardsStatistics.KEY, Document.class);
        return Serializable.from(rewardsStatsDocument, new RewardsStatistics(0, 0, 0));
    }

    public RewardsStatistics getRewardStatistic(SlimePlayer player) {
        return this.getRewardStatistic(player.getUUID());
    }

    public void save(SlimePlayer player, String key, Serializable data) {
        UUID uuid = player.getUUID();
        MongoCollection<Document> statisticsCollection = this.database.get("statistics");

        Document update = new Document("$set", new Document(key, data.serialize()));
        statisticsCollection.updateOne(Filters.eq("uuid", uuid.toString()), update);
    }

    private Document load(UUID uuid) {
        MongoCollection<Document> statisticsCollection = this.database.get("statistics");
        Document statisticsDocument = statisticsCollection.find(Filters.eq("uuid", uuid.toString())).first();
        if (statisticsDocument == null) {
            statisticsDocument = new Document("uuid", uuid.toString());
            statisticsCollection.insertOne(statisticsDocument);
        }
        return statisticsDocument;
    }

}
