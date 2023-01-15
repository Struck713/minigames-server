package com.noah.smg.player.listeners;

import com.noah.smg.Hub;
import com.noah.smg.game.Game;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.GameState;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.scoreboard.boards.LobbyScoreboard;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.player.PlayerUtil;
import com.noah.smg.util.player.TitleUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.permissions.PermissionAttachment;

import java.util.UUID;

public class PlayerLoginListener implements Listener {

    private PlayerDataManager playerManager;
    private UUIDManager uuidManager;
    private GameHandler gameHandler;

    public PlayerLoginListener(PlayerDataManager playerManager, UUIDManager uuidManager, GameHandler gameHandler) {
        this.playerManager = playerManager;
        this.uuidManager = uuidManager;
        this.gameHandler = gameHandler;
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        event.setJoinMessage(null);
        final Player player = event.getPlayer();
        final UUID uuid = player.getUniqueId();
        final Location spawn = ServerConstants.getSpawnLocation();

        player.teleport(spawn);

        PlayerData connectedPlayer = this.playerManager.load(uuid, player.getName());
        connectedPlayer.loadScoreboard(new LobbyScoreboard());

        this.uuidManager.record(uuid, player.getName());

        PlayerUtil.resetHealth(player);
        PlayerUtil.giveJoinItems(player);

        // set tablist
        player.setPlayerListHeaderFooter(
                "\n" + ChatColor.YELLOW + ChatColor.BOLD + "Struck's Minigames\n",
                "\n" + ChatColor.GRAY + "Current games available:\n" + GameItems.getStringList());

        this.playerManager.sendStaffMessage(RankData.MEMBER, "Join", ChatColor.WHITE + player.getName() + ChatColor.GRAY + " joined.");

        TitleUtil.sendTitle(player,
                ChatColor.YELLOW + ChatColor.BOLD.toString() + "Struck's Minigames",
                ChatColor.WHITE + "Welcome back, " + connectedPlayer.getDisplayName(ChatColor.WHITE) + "!");

    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        event.setQuitMessage(null);
        final Player player = event.getPlayer();
        final PlayerData playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) return;

        final GameLobby gameLobby = this.gameHandler.getLobby(playerData);
        if (gameLobby != null) {
            final Game game = gameLobby.getGame();
            if (game.getGameState() == GameState.STARTED) {
                game.kill(playerData, "died");
            }
            gameLobby.leave(playerData);
        }

        this.playerManager.save(playerData);
        this.playerManager.sendStaffMessage(RankData.MEMBER, "Join", ChatColor.WHITE + player.getName() + ChatColor.GRAY + " left.");
    }
}
