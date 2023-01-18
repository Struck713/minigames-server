package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.games.egghunt.EggHunt;
import com.noah.smg.game.games.gulag.Gulag;
import com.noah.smg.game.games.tnttag.TNTTag;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapManager;
import com.noah.smg.game.portal.GameLeavePortal;
import com.noah.smg.game.portal.GamePortal;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class GameHandler {

    private Hub hub;
    private ArrayList<GameLobby> lobbies;
    private ArrayList<LivingEntity> spawnedEntities;

    public GameHandler(final Hub hub, final PlayerDataManager playerManager) {
        this.hub = hub;
        this.lobbies = new ArrayList<>();
        this.spawnedEntities = new ArrayList<>();
        new GameListener(hub, playerManager, this);

        for (int i = 0; i < 2; ++i) {
            this.lobbies.add(new GameLobby(hub, this, playerManager, i, new TNTTag(playerManager)));
        }

        for (int i = 0; i < 2; ++i) {
            this.lobbies.add(new GameLobby(hub, this, playerManager, i, new EggHunt(playerManager)));
        }

        for (int i = 0; i < 2; ++i) {
            this.lobbies.add(new GameLobby(hub, this, playerManager, i, new Gulag(playerManager)));
        }

        for (final GameLobby lobby : this.lobbies) {
            lobby.loop();
        }
        new GamePortal(GameItems.TNTTAG, new Location(ServerConstants.getHubWorld(), 8.5, 66, 14.5, 90.0f, 0.0f), this, playerManager).loop(hub);
        new GamePortal(GameItems.EGG_HUNT, new Location(ServerConstants.getHubWorld(), -7.5, 66, 14.5, -90, 0), this, playerManager).loop(hub);
        new GamePortal(GameItems.GULAG, new Location(ServerConstants.getHubWorld(), 8.5, 66, 26.5, 90, 0), this, playerManager).loop(hub);
        new GameLeavePortal(new Location(ServerConstants.getHubWorld(), -6.5, 66.0, 0.5, -90.0f, 0.0f), this, playerManager).loop(hub);
    }

    public void join(final PlayerData player, final GameLobby lobby) {
        final Player bukkitPlayer = player.toBukkit();
        if (this.hasLobby(player)) {
            bukkitPlayer.sendMessage(Lang.get("Game", ChatColor.RED + "You are already in a lobby!"));
            return;
        }
        bukkitPlayer.sendMessage(Lang.get("Game", "Joining " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + ".."));
        lobby.join(player);
    }

    public void join(final PlayerData player, final String gameName) {
        final Player bukkitPlayer = player.toBukkit();
        final ArrayList<GameLobby> lobbies = this.search(gameName);
        boolean found = false;
        for (final GameLobby lobby : lobbies) {
            if (lobby.isFull()) {
                continue;
            }
            found = true;
            this.join(player, lobby);
            break;
        }
        if (!found) {
            bukkitPlayer.sendMessage(Lang.get("Game", ChatColor.RED + "There are no available lobbies for this game!"));
            return;
        }
        lobbies.clear();
    }

    public void leave(final PlayerData player) {
        final Player bukkitPlayer = player.toBukkit();
        final GameLobby lobby = this.getLobby(player);
        if (lobby != null) {
            lobby.leave(player);
            bukkitPlayer.sendMessage(Lang.get("Game", "Left " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
            return;
        }
        bukkitPlayer.sendMessage(Lang.get("Game", ChatColor.RED + "You aren't currently in a game lobby."));
    }

    public GameLobby getLobby(final PlayerData player) {
        for (final GameLobby lobby : this.getLobbies()) {
            final Game game = lobby.getGame();
            if (game.getPlayers().contains(player)) {
                return lobby;
            }
        }
        return null;
    }

    public boolean hasLobby(final PlayerData player) {
        return this.getLobby(player) != null;
    }

    public GameLobby findExact(final String gameName, final int id) {
        final ArrayList<GameLobby> lobbies = this.search(gameName);
        for (final GameLobby lobby : lobbies) {
            if (lobby.getId() == id) {
                return lobby;
            }
        }
        return null;
    }

    public ArrayList<GameLobby> search(final String gameName) {
        final ArrayList<GameLobby> ret = new ArrayList<GameLobby>();
        for (final GameLobby lobby : this.getLobbies()) {
            final String name = lobby.getGame().getName();
            if (name.equalsIgnoreCase(gameName) || name.toLowerCase().startsWith(gameName.toLowerCase())) {
                ret.add(lobby);
            }
        }
        return ret;
    }

    public void cleanMaps() {
        for (final GameLobby lobby : this.getLobbies()) {
            final MapManager mapManager = lobby.getMapManager();
            for (final Map map : mapManager.getMaps()) {
                if (map.isLoaded()) map.unload();
            }
        }
    }

    public void cleanEntities() {
        for (final LivingEntity ent : this.spawnedEntities) {
            ent.setHealth(0.0);
            ent.damage(100.0);
            ent.remove();
        }
        this.spawnedEntities.clear();
    }

    public ArrayList<GameLobby> getLobbies() {
        return this.lobbies;
    }

    public ArrayList<LivingEntity> getSpawnedEntities() {
        return this.spawnedEntities;
    }
}
