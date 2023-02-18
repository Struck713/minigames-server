package com.noah.mg.player;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.database.Database;
import com.noah.mg.database.Queries;
import com.noah.mg.database.Serializable;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameLobby;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.player.statistics.TimeStats;
import com.noah.mg.scoreboard.boards.LobbyScoreboard;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.PlayerUtil;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class PlayerManager {

    private Hub plugin;
    private Database database;
    private LogManager logManager;
    private StatisticsManager statisticsManager;
    private ArrayList<PlayerData> players;

    public PlayerManager(Hub plugin, Database database, LogManager logManager, StatisticsManager statisticsManager) {
        this.plugin = plugin;
        this.database = database;
        this.logManager = logManager;
        this.statisticsManager = statisticsManager;
        this.players = new ArrayList<>();
    }

    public PlayerData getByUUID(UUID uuid) {
        return this.players.stream()
                .filter(player -> player.getUUID().equals(uuid))
                .findFirst()
                .orElse(null);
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
        collection.updateOne(Filters.eq("uuid", playerData.getUUID().toString()), Queries.set(playerData.serialize()));

        this.players.remove(playerData);
        playerData.destroy();
    }

    public void sendStaffMessage(Ranks lowest, String module, String message, String... args) {
        String staffMessage = Lang.important(module, message, args);
        for (final PlayerData player : this.players) {
            if (player.getRank().getPower() >= lowest.getPower()) player.sendMessage(staffMessage);
        }
    }

    public void transport(PlayerData player) {
        if (!player.isGame()) {
            player.sendMessage(Lang.wrong("Transport", "You are already in the hub!"));
            return;
        }

        this.leaveGame(player);
        Player bukkitPlayer = player.toBukkit();
        PlayerUtil.reset(bukkitPlayer);
        PlayerUtil.giveJoinItems(bukkitPlayer);

        player.setScoreboard(new LobbyScoreboard());
        player.teleport(ServerConstants.getSpawnLocation());
        this.updateVisibility(player);

        player.sendMessage(Lang.get("Transport", "You returned to the hub."));
    }

    public void transport(PlayerData player, PlayerData target) {
        if (isSameLocation(player, target)) {
            player.sendMessage(Lang.wrong("Transport", "You are already in the same lobby as %s!", target.getName()));
            return;
        }

        player.sendMessage(Lang.get("Transport", "You were sent to %s.", target.getName()));
        if (target.isGame()) {
            this.transport(player, target.getGame().getLobby());
            return;
        }
        this.transport(player);
    }

    public void transport(PlayerData player, GameLobby lobby) {
        if (isSameLocation(player, lobby.getGame())) {
            player.sendMessage(Lang.wrong("Transport", "You are already in that game lobby."));
            return;
        }

        Ranks requiredRank = lobby.getGame().getRequiredRank();
        if (requiredRank.getPower() > player.getRank().getPower()) {
            player.sendMessage(Lang.wrong("Transport", "This lobby requires you to be ranked %s or higher!", requiredRank.getPrefix()));
            return;
        }

        if (player.isGame()) this.leaveGame(player);
        player.sendMessage(Lang.get("Transport", "You are being sent to " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
        lobby.join(player);

        this.updateVisibility(player);
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[JOINED: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    private boolean isSameLocation(PlayerData player, Game game) { return player.isGame() && player.getGame().equals(game); }
    private boolean isSameLocation(PlayerData player, PlayerData target) {
        if (!(target.isGame() || player.isGame())) return true;
        return isSameLocation(player, target.getGame());
    }

    private void leaveGame(PlayerData player) {
        Game game = player.getGame();
        GameLobby lobby = game.getLobby();

        lobby.leave(player);
        player.sendMessage(Lang.get("Game", "You left " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[LEFT: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    public void updateVisibility(PlayerData playerData) {
        Player bukkitPlayer = playerData.toBukkit();
        initialHide(bukkitPlayer);

        Game game = playerData.getGame();
        if (game == null) {
            this.players
                    .stream()
                    .filter(player -> !player.isGame())
                    .map(PlayerData::toBukkit)
                    .forEach(player -> {
                        showPlayer(player, bukkitPlayer);
                        showPlayer(bukkitPlayer, player);
                    });
            return;
        }

        game.getPlayers()
                .stream()
                .map(PlayerData::toBukkit)
                .forEach(player -> {
                    showPlayer(player, bukkitPlayer);
                    showPlayer(bukkitPlayer, player);
                });
    }

    private void initialHide(Player player) {
        Bukkit.getOnlinePlayers().forEach(toHide -> {
            hidePlayer(player, toHide);
            hidePlayer(toHide, player);
        });
    }

    private void showPlayer(Player player, Player toShow) {
        if (player.equals(toShow)) return;
        if (player.canSee(toShow)) return;
        player.showPlayer(this.plugin, toShow);
    }

    private void hidePlayer(Player player, Player toHide) {
        if (player.equals(toHide)) return;
        if (!player.canSee(toHide)) return;
        player.hidePlayer(this.plugin, toHide);
    }

    public List<PlayerData> getPlayers() {
        return this.players;
    }
}
