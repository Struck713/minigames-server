package com.noah.smg.player.statistics;

import com.google.common.collect.ImmutableList;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.database.Database;
import com.noah.smg.database.Serializable;
import com.noah.smg.game.kit.Kit;
import com.noah.smg.player.data.PlayerData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.bson.Document;
import org.bukkit.entity.Player;
import com.noah.smg.hub.GameItems;

import java.util.*;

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

    public void addKit(PlayerData player, String gameName, Kit kit) {
        GameStats gameData = this.getGameStatistic(player, gameName);
        gameData.add(kit);
        this.save(player, StatisticsManager.GAME_KEY + "." + gameName, gameData);
    }

    public void setTimeStatistics(PlayerData data, TimeStats stats) {
        this.save(data, StatisticsManager.TIME_KEY, stats);
    }

    public void setRewardStatistics(PlayerData playerData, RewardsStats rewardsStats) {
        this.save(playerData, StatisticsManager.REWARDS_KEY, rewardsStats);
    }

    public GameStats getGameStatistic(UUID uuid, String gameName) {
        Document document = this.load(uuid);
        Document gameData = document.get(StatisticsManager.GAME_KEY, Document.class);
        if (gameData == null) return new GameStats(0, 0, new ArrayList<>());

        Document gameDataDocument = gameData.get(gameName, Document.class);
        return Serializable.from(gameDataDocument, new GameStats(0, 0, new ArrayList<>()));
    }

    public GameStats getGameStatistic(PlayerData player, String gameName) {
        return this.getGameStatistic(player.getUUID(), gameName);
    }

    public List<Pair<String, GameStats>> getAllGameStatistics(PlayerData player) {
        return this.getAllGameStatistics(player.getUUID());
    }

    public List<Pair<String, GameStats>> getAllGameStatistics(UUID uuid) {
        Document document = this.load(uuid);
        Document gameData = document.get(StatisticsManager.GAME_KEY, Document.class);
        List<Pair<String, GameStats>> list = new ArrayList<>();
        for (GameItems item : GameItems.values()) {
            String name = item.getName();
            GameStats stats = Serializable.from(gameData.get(name, Document.class), new GameStats(0, 0, new ArrayList<>()));
            list.add(Pair.of(name, stats));
        }
        return list;
    }

    public TimeStats getTimeStatistic(UUID uuid) {
        Document document = this.load(uuid);
        Document timeStatsDocument = document.get(StatisticsManager.TIME_KEY, Document.class);
        return Serializable.from(timeStatsDocument, new TimeStats(0, 0));
    }

    public TimeStats getTimeStatistic(PlayerData player) {
        return this.getTimeStatistic(player.getUUID());
    }

    public RewardsStats getRewardStatistic(UUID uuid) {
        Document document = this.load(uuid);
        Document rewardsStatsDocument = document.get(StatisticsManager.REWARDS_KEY, Document.class);
        return Serializable.from(rewardsStatsDocument, new RewardsStats(0, 0, 0));
    }

    public RewardsStats getRewardStatistic(PlayerData player) {
        return this.getRewardStatistic(player.getUUID());
    }

    public void save(PlayerData player, String key, Serializable data) {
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
