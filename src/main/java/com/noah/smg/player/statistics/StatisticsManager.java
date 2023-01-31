package com.noah.smg.player.statistics;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.database.Database;
import com.noah.smg.database.Serializable;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.GameStats;
import com.noah.smg.player.statistics.TimeStats;
import lombok.AllArgsConstructor;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@AllArgsConstructor
public class StatisticsManager {

    private static final String GAME_KEY = "game";
    private static final String TIME_KEY = "time";
    private static final String REWARDS_KEY = "rewards";

    private Database database;

    public void addGameStatistic(PlayerData player, String gameName, boolean won) {
        GameStats gameData = this.getGameStatistic(player, gameName);
        gameData.add(won);
        this.save(player, StatisticsManager.GAME_KEY + "." + gameName, gameData);
    }

    public GameStats getGameStatistic(PlayerData player, String gameName) {
        Document document = this.load(player);
        Document gameData = document.get(StatisticsManager.GAME_KEY, Document.class);
        if (gameData == null) return new GameStats(0, 0);

        Document gameDataDocument = gameData.get(gameName, gameData);
        return Serializable.from(gameDataDocument, new GameStats(0, 0));
    }

    public void setTimeStatistics(PlayerData data, TimeStats stats) {
        this.save(data, StatisticsManager.TIME_KEY, stats);
    }

    public TimeStats getTimeStatistic(PlayerData player) {
        Document document = this.load(player);
        Document timeStatsDocument = document.get(StatisticsManager.TIME_KEY, Document.class);
        return Serializable.from(timeStatsDocument, new TimeStats(0, 0));
    }

    public void setRewardStatistics(PlayerData playerData, RewardsStats rewardsStats) {
        this.save(playerData, StatisticsManager.REWARDS_KEY, rewardsStats);
    }

    public RewardsStats getRewardStatistic(PlayerData player) {
        Document document = this.load(player);
        Document rewardsStatsDocument = document.get(StatisticsManager.REWARDS_KEY, Document.class);
        return Serializable.from(rewardsStatsDocument, new RewardsStats(0, 0, 0));
    }

    private Document load(PlayerData data) {
        UUID uuid = data.getUUID();
        MongoCollection<Document> statisticsCollection = this.database.get("statistics");
        Document statisticsDocument = statisticsCollection.find(Filters.eq("uuid", uuid.toString())).first();
        if (statisticsDocument == null) {
            statisticsDocument = new Document("uuid", uuid.toString());
            statisticsCollection.insertOne(statisticsDocument);
        }
        return statisticsDocument;
    }

    public void save(PlayerData player, String key, Serializable data) {
        UUID uuid = player.getUUID();
        MongoCollection<Document> statisticsCollection = this.database.get("statistics");

        Document update = new Document("$set", new Document(key, data.serialize()));
        statisticsCollection.updateOne(Filters.eq("uuid", uuid.toString()), update);
    }
}
