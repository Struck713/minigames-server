package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.games.boatrace.BoatRace;
import com.noah.smg.game.games.egghunt.EggHunt;
import com.noah.smg.game.games.gulag.Gulag;
import com.noah.smg.game.games.tnttag.TNTTag;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapManager;
import com.noah.smg.game.portal.GameLeavePortal;
import com.noah.smg.game.portal.GamePortal;
import com.noah.smg.hub.GameItems;
import com.noah.smg.hub.log.LogData;
import com.noah.smg.hub.log.LogManager;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.world.EntityUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class GameHandler {

    private Hub hub;
    private LogManager logManager;
    private ArrayList<GameLobby> lobbies;
    private ArrayList<LivingEntity> spawnedEntities;

    public GameHandler(Hub hub, PlayerDataManager playerManager, LogManager logManager) {
        this.hub = hub;
        this.logManager = logManager;
        this.lobbies = new ArrayList<>();
        this.spawnedEntities = new ArrayList<>();
        new GameListener(hub, playerManager, this);

        for (int i = 0; i < 2; ++i) this.lobbies.add(new GameLobby(hub, this, playerManager, i, new TNTTag(playerManager)));
        for (int i = 0; i < 2; ++i) this.lobbies.add(new GameLobby(hub, this, playerManager, i, new EggHunt(playerManager)));
        for (int i = 0; i < 2; ++i) this.lobbies.add(new GameLobby(hub, this, playerManager, i, new Gulag(playerManager)));
        for (int i = 0; i < 2; ++i) this.lobbies.add(new GameLobby(hub, this, playerManager, i, new BoatRace(playerManager)));

        for (GameLobby lobby : this.lobbies) lobby.loop();
        new GamePortal(GameItems.TNTTAG, new Location(ServerConstants.getHubWorld(), 8.5, 66, 14.5, 90.0f, 0.0f), this, playerManager).loop(hub);
        new GamePortal(GameItems.EGG_HUNT, new Location(ServerConstants.getHubWorld(), -7.5, 66, 14.5, -90f, 0f), this, playerManager).loop(hub);
        new GamePortal(GameItems.GULAG, new Location(ServerConstants.getHubWorld(), 8.5, 66, 26.5, 90f, 0f), this, playerManager).loop(hub);
        new GamePortal(GameItems.BOAT_RACE, new Location(ServerConstants.getHubWorld(), -7.5, 66, 26.5, -90f, 0f), this, playerManager).loop(hub);
        new GameLeavePortal(new Location(ServerConstants.getHubWorld(), -6.5, 66.0, 0.5, -90.0f, 0.0f), this, playerManager).loop(hub);
    }

    public void join(PlayerData player, GameLobby lobby) {
        if (this.hasLobby(player)) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You are already in a lobby!"));
            return;
        }

        player.sendMessage(Lang.get("Game", "Joining " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + ".."));
        lobby.join(player);
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[JOINED: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    public void join(final PlayerData player, final String gameName) {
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

    public void leave(final PlayerData player) {
        final GameLobby lobby = this.getLobby(player);
        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You aren't currently in a game lobby."));
            return;
        }

        lobby.leave(player);
        player.sendMessage(Lang.get("Game", "Left " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[LEFT: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    public GameLobby getLobby(final PlayerData player) {
        return this.lobbies.stream()
                .filter(lobby -> lobby.getGame().getPlayers().contains(player))
                .findFirst()
                .orElse(null);
    }

    public boolean hasLobby(final PlayerData player) {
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
