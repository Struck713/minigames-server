package com.noah.smg.player;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.Hub;
import com.noah.smg.database.Database;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bson.Document;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.UUID;

public class PlayerDataManager {

    private Database database;
    private ArrayList<PlayerData> connectedPlayers;

    public PlayerDataManager(Database database) {
        this.database = database;
        this.connectedPlayers = new ArrayList<>();
    }

    public PlayerData getByUUID(final UUID uuid) {
        for (final PlayerData player : this.connectedPlayers) {
            if (player.getUUID().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public PlayerData getByPlayer(final Player player) {
        return this.getByUUID(player.getUniqueId());
    }

    public PlayerData getByName(final String name) {
        for (final PlayerData player : this.connectedPlayers) {
            final Player bukkitPlayer = player.getPlayer();
            if (bukkitPlayer.getName().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    public PlayerData load(UUID uuid, String name) {
        final MongoCollection<Document> collection = this.database.get("players");
        Document document = collection.find(new Document("uuid", uuid.toString())).first();

        PlayerData playerData;
        if (document == null) {
            playerData = new PlayerData(uuid, RankData.MEMBER, 0, new LevelData(uuid, 0, 0));
            collection.insertOne(playerData.serialize());
        } else {
            String rawJson = document.toJson();
            playerData = Hub.GSON.fromJson(rawJson, PlayerData.class);
        }

        playerData.setFlags(PlayerData.Flags.defaults());

        this.connectedPlayers.add(playerData);
        return playerData;
    }

    public void save(final PlayerData playerData) {
        final MongoCollection<Document> collection = this.database.get("players");
        collection.updateOne(Filters.eq("uuid", playerData.getUUID().toString()), Database.set(playerData.serialize()));
        this.connectedPlayers.remove(playerData);
    }

    public void sendStaffMessage(final RankData lowest, final String module, final String message) {
        final String staffMessage = Lang.get(ChatColor.RED + module, ChatColor.ITALIC + message);
        for (final PlayerData player : this.connectedPlayers) {
            if (player.getRank().getPower() > lowest.getPower()) {
                player.getPlayer().sendMessage(staffMessage);
            }
        }
    }

    public ArrayList<PlayerData> getConnectedPlayers() {
        return this.connectedPlayers;
    }
}
