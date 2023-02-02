package com.noah.smg.player.listeners;

import com.noah.smg.event.Events;
import com.noah.smg.game.Game;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.hub.GameItems;
import com.noah.smg.event.PlayerDataEvent;
import com.noah.smg.player.log.LogData;
import com.noah.smg.player.log.LogManager;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.PlayerVisibilityManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.scoreboard.boards.LobbyScoreboard;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.player.PlayerUtil;
import com.noah.smg.util.player.TitleUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Date;
import java.util.UUID;

public class PlayerLoginListener implements Listener {

    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private GameHandler gameHandler;
    private LogManager logManager;
    private PlayerVisibilityManager visibilityManager;

    public PlayerLoginListener(PlayerManager playerManager,
                               UUIDManager uuidManager,
                               GameHandler gameHandler,
                               LogManager logManager,
                               PlayerVisibilityManager visibilityManager) {
        this.playerManager = playerManager;
        this.uuidManager = uuidManager;
        this.gameHandler = gameHandler;
        this.logManager = logManager;
        this.visibilityManager = visibilityManager;
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        event.setJoinMessage(null);

        final Player player = event.getPlayer();
        final UUID uuid = player.getUniqueId();
        final Location spawn = ServerConstants.getSpawnLocation();

        player.teleport(spawn);
        this.uuidManager.record(uuid, player.getName());

        PlayerData playerData = this.playerManager.load(uuid);
        Events.call(new PlayerDataEvent(playerData, PlayerDataEvent.Status.JOIN_SERVER));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);

        Player player = event.getPlayer();
        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) return;
        Events.call(new PlayerDataEvent(playerData, PlayerDataEvent.Status.QUIT_SERVER));
    }

    @EventHandler
    public void onStatusChange(PlayerDataEvent event) {
        PlayerDataEvent.Status status = event.getStatus();
        PlayerData playerData = event.getPlayerData();
        Player player = playerData.toBukkit();

        if (status == PlayerDataEvent.Status.JOIN_SERVER) {

            playerData.setScoreboard(new LobbyScoreboard());

            this.visibilityManager.update(playerData);

            PlayerUtil.reset(player);
            PlayerUtil.giveJoinItems(player);

            // set tablist
            player.setPlayerListHeaderFooter(
                    "\n" +  ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + ServerConstants.SERVER_NAME + "\n",
                    "\n" + ChatColor.GRAY + "Current games available:\n" + GameItems.listNames() + "\n");

            this.playerManager.sendStaffMessage(RankData.MEMBER, "Join", ChatColor.WHITE + player.getName() + ChatColor.GRAY + " joined.");
            this.logManager.log(new LogData(playerData.getUUID(), new Date(), "[JOINED]", LogData.Flags.STATUS));

            TitleUtil.sendTitle(player,
                    ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + ServerConstants.SERVER_NAME,
                    ChatColor.WHITE + "Welcome back, " + playerData.getDisplayName(ChatColor.WHITE) + "!");
            return;
        }

        if (status == PlayerDataEvent.Status.QUIT_SERVER) {
            GameLobby gameLobby = this.gameHandler.getLobby(playerData);
            if (gameLobby != null) {
                final Game game = gameLobby.getGame();
                if (game.getState() == Game.State.STARTED) game.kill(playerData, "died");
                gameLobby.leave(playerData);
            }

            this.visibilityManager.update(playerData);

            this.playerManager.save(playerData);
            this.playerManager.sendStaffMessage(RankData.MEMBER, "Join", ChatColor.WHITE + player.getName() + ChatColor.GRAY + " left.");
            this.logManager.log(new LogData(playerData.getUUID(), new Date(), "[LEFT]", LogData.Flags.STATUS));
            return;
        }
    }

}
