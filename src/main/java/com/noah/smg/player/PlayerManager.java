package com.noah.smg.player;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.database.Database;
import com.noah.smg.database.Serializable;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.player.statistics.TimeStats;
import com.noah.smg.util.Lang;
import org.bson.Document;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerManager {

    private Database database;
    private StatisticsManager statisticsManager;
    private ArrayList<PlayerData> players;

    public PlayerManager(Database database, StatisticsManager statisticsManager) {
        this.database = database;
        this.statisticsManager = statisticsManager;
        this.players = new ArrayList<>();
    }

    public PlayerData getByUUID(final UUID uuid) {
        for (final PlayerData player : this.players) {
            if (player.getUUID().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public PlayerData getByPlayer(Player player) {
        return this.getByUUID(player.getUniqueId());
    }

    public PlayerData getByName(String name) {
        for (final PlayerData player : this.players) {
            final Player bukkitPlayer = player.toBukkit();
            if (bukkitPlayer.getName().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    public PlayerData load(Player player) {
        UUID uuid = player.getUniqueId();
        PlayerData playerData = this.loadOfflinePlayer(uuid);

        playerData.setPlayer(player);
        playerData.setFlags(PlayerData.Flags.defaults());

        TimeStats timeStats = this.statisticsManager.getTimeStatistic(playerData);
        timeStats.setLast(System.currentTimeMillis());
        this.statisticsManager.setTimeStatistics(playerData, timeStats);

        this.players.add(playerData);
        return playerData;
    }

    public PlayerData loadOfflinePlayer(UUID uuid) {
        final MongoCollection<Document> playersCollection = this.database.get("players");
        Document playerDataDocument = playersCollection.find(new Document("uuid", uuid.toString())).first();
        return Serializable.from(playersCollection, playerDataDocument, new PlayerData(uuid));
    }

    public void save(PlayerData playerData) {
        TimeStats timeStats = this.statisticsManager.getTimeStatistic(playerData);
        timeStats.compute();
        this.statisticsManager.setTimeStatistics(playerData, timeStats);

        final MongoCollection<Document> collection = this.database.get("players");
        collection.updateOne(Filters.eq("uuid", playerData.getUUID().toString()), Database.set(playerData.serialize()));

        this.players.remove(playerData);
        playerData.destroy();
    }

    public void sendStaffMessage(Ranks lowest, String module, String message) {
        String staffMessage = Lang.important(module, message);
        for (final PlayerData player : this.players) {
            if (player.getRank().getPower() >= lowest.getPower()) player.sendMessage(staffMessage);
        }
    }

    public void sendFlaggedMessage(PlayerData.Flags flag, String module, String message, List<PlayerData> exemptions) {
        String staffMessage = Lang.important(module, message);
        for (final PlayerData player : this.players) {
            if (exemptions.contains(player)) continue;
            if (player.getFlag(flag)) player.sendMessage(staffMessage);
        }
    }

    public List<PlayerData> getPlayers() {
        return this.players;
    }
}
