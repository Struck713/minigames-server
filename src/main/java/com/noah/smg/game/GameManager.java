package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapManager;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.PlayerVisibilityManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.log.LogData;
import com.noah.smg.player.log.LogManager;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.util.Lang;
import com.noah.smg.util.world.EntityUtil;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class GameManager {

    private Hub plugin;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    @Setter private PlayerVisibilityManager visibilityManager;
    private LogManager logManager;
    private ArrayList<GameLobby> lobbies;
    private ArrayList<LivingEntity> spawnedEntities;

    public GameManager(Hub plugin, PlayerManager playerManager, StatisticsManager statisticsManager, LogManager logManager) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
        this.logManager = logManager;
        this.lobbies = new ArrayList<>();
        this.spawnedEntities = new ArrayList<>();
        new GameListener(this.plugin, this.playerManager, this, this.statisticsManager);

        this.createLobby("TNT Tag");
        this.createLobby("Boat Race");
        this.createLobby("Dogfight");
        //this.createLobby("Gulag");
    }

    public void join(PlayerData player, GameLobby lobby) {
        if (this.hasLobby(player)) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You are already in a lobby!"));
            return;
        }

        player.sendMessage(Lang.get("Game", "Joining " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + ".."));
        lobby.join(player);

        this.visibilityManager.update(player);
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[JOINED: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    public void join(PlayerData player, String gameName) {
        List<GameLobby> lobbies = this.search(gameName);
        GameLobby lobby = lobbies.stream()
                .filter(needle -> !needle.isFull())
                .findFirst()
                .orElse(null);

        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "There are no available lobbies for this game!"));
            return;
        }

        this.join(player, lobby);
        lobbies.clear();
    }

    public void leave(PlayerData player) {
        final GameLobby lobby = this.getLobby(player);
        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You aren't currently in a game lobby."));
            return;
        }

        lobby.leave(player);
        player.sendMessage(Lang.get("Game", "Left " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
        this.visibilityManager.update(player);
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[LEFT: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    public GameLobby createLobby(String gameName) {
        int currentId = (int)this.lobbies.stream().filter(gameLobby -> gameLobby.getGame().getName().equalsIgnoreCase(gameName)).count();

        GameItems item = GameItems.from(gameName);
        Game game = item.newInstance();
        if (game == null) return null;

        GameLobby newLobby = new GameLobby(this.plugin, this, this.playerManager, this.statisticsManager, currentId, game);
        newLobby.loop();

        game.setPlugin(this.plugin);
        game.setPlayerManager(this.playerManager);
        game.setLobby(newLobby);

        this.lobbies.add(newLobby);

        return newLobby;
    }

    public GameLobby getLobby(PlayerData player) {
        return this.lobbies.stream()
                .filter(lobby -> lobby.getGame().getPlayers().contains(player))
                .findFirst()
                .orElse(null);
    }

    public boolean hasLobby(PlayerData player) {
        return this.getLobby(player) != null;
    }

    public GameLobby findExact(String gameName, int id) {
        final List<GameLobby> lobbies = this.search(gameName);
        return lobbies.stream()
                .filter(lobby -> lobby.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<GameLobby> search(final String gameName) {
        return this.lobbies.stream().filter(lobby -> {
            String name = lobby.getGame().getName();
            return name.equalsIgnoreCase(gameName);
        }).collect(Collectors.toList());
    }

    public void cleanMaps() {
        this.lobbies.stream()
                .map(GameLobby::getMapManager)
                .map(MapManager::getMaps)
                .flatMap(List::stream)
                .filter(Map::isLoaded)
                .forEach(Map::unload);
    }

    public void cleanEntities() {
        this.spawnedEntities.forEach(EntityUtil::kill);
        this.spawnedEntities.clear();
    }

    public ArrayList<GameLobby> getLobbies() {
        return this.lobbies;
    }

    public ArrayList<LivingEntity> getSpawnedEntities() {
        return this.spawnedEntities;
    }
}
