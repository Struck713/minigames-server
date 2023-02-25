package com.noah.mg.player.statistics;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.Database;
import com.noah.mg.database.Serializable;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.SlimePlayer;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class StatisticsManager {

    private static final String GAME_KEY = "game";
    private static final String TIME_KEY = "time";
    private static final String REWARDS_KEY = "rewards";

    private Database database;

    public void addGameStatistic(SlimePlayer player, String gameName, boolean won) {
        GameStatistics gameData = this.getGameStatistic(player, gameName);
        gameData.add(won);
        this.save(player, StatisticsManager.GAME_KEY + "." + gameName, gameData);
    }

    public void addKit(SlimePlayer player, String gameName, Kit kit) {
        GameStatistics gameData = this.getGameStatistic(player, gameName);
        gameData.add(kit);
        this.save(player, StatisticsManager.GAME_KEY + "." + gameName, gameData);
    }

    public void setTimeStatistics(SlimePlayer data, TimeStats stats) {
        this.save(data, StatisticsManager.TIME_KEY, stats);
    }

    public void setRewardStatistics(SlimePlayer playerData, RewardsStats rewardsStats) {
        this.save(playerData, StatisticsManager.REWARDS_KEY, rewardsStats);
    }

    public GameStatistics getGameStatistic(UUID uuid, String gameName) {
        Document document = this.load(uuid);
        Document gameData = document.get(StatisticsManager.GAME_KEY, Document.class);
        if (gameData == null) return new GameStatistics(0, 0, new ArrayList<>());

        Document gameDataDocument = gameData.get(gameName, Document.class);
        return Serializable.from(gameDataDocument, new GameStatistics(0, 0, new ArrayList<>()));
    }

    public GameStatistics getGameStatistic(SlimePlayer player, String gameName) {
        return this.getGameStatistic(player.getUUID(), gameName);
    }

    public List<Pair<String, GameStatistics>> getAllGameStatistics(SlimePlayer player) {
        return this.getAllGameStatistics(player.getUUID());
    }

    public List<Pair<String, GameStatistics>> getAllGameStatistics(UUID uuid) {
        Document document = this.load(uuid);
        Document gameData = document.get(StatisticsManager.GAME_KEY, Document.class);

        List<Pair<String, GameStatistics>> list = new ArrayList<>();
        for (GameItems item : GameItems.values()) {
            String name = item.getName();
            if (gameData == null) {
                list.add(Pair.of(name, new GameStatistics(0, 0, Collections.emptyList())));
            } else {
                GameStatistics stats = Serializable.from(gameData.get(name, Document.class), new GameStatistics(0, 0, new ArrayList<>()));
                list.add(Pair.of(name, stats));
            }
        }
        return list;
    }

    public TimeStats getTimeStatistic(UUID uuid) {
        Document document = this.load(uuid);
        Document timeStatsDocument = document.get(StatisticsManager.TIME_KEY, Document.class);
        return Serializable.from(timeStatsDocument, new TimeStats(0, 0));
    }

    public TimeStats getTimeStatistic(SlimePlayer player) {
        return this.getTimeStatistic(player.getUUID());
    }

    public RewardsStats getRewardStatistic(UUID uuid) {
        Document document = this.load(uuid);
        Document rewardsStatsDocument = document.get(StatisticsManager.REWARDS_KEY, Document.class);
        return Serializable.from(rewardsStatsDocument, new RewardsStats(0, 0, 0));
    }

    public RewardsStats getRewardStatistic(SlimePlayer player) {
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
