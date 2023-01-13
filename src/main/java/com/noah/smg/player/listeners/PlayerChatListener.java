package com.noah.smg.player.listeners;

import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.hub.log.LogData;
import com.noah.smg.hub.log.LogManager;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Date;

public class PlayerChatListener implements Listener {

    private GameHandler gameHandler;
    private PlayerDataManager playerManager;
    private LogManager logManager;

    public PlayerChatListener(GameHandler gameHandler, PlayerDataManager playerManager, LogManager logManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.logManager = logManager;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        event.setCancelled(true);

        Player player = event.getPlayer();
        String message = event.getMessage();
        PlayerData sender = this.playerManager.getByPlayer(player);
        LevelData levelData = sender.getLevels();

        String level = ChatColor.GOLD.toString() + levelData.getLevel();
        String format = 
                level + " " + sender.getDisplayName(ChatColor.GRAY) + ChatColor.WHITE + " " + message;;

        if (!sender.getFlag(PlayerData.Flags.GAME)) {
            for (PlayerData recievers : this.playerManager.getConnectedPlayers()) {
                Player bukkitPlayer = recievers.getPlayer();
                if (recievers.getFlag(PlayerData.Flags.GAME)) {
                    continue;
                }

                bukkitPlayer.sendMessage(format);
            }
            logManager.log(new LogData(player.getUniqueId(), new Date(), message));
            return;
        }

        GameLobby lobby = gameHandler.getLobby(sender);
        if (lobby == null) return;
        for (PlayerData recievers : lobby.getGame().getPlayers()) recievers.getPlayer().sendMessage(format);
        logManager.log(new LogData(player.getUniqueId(), new Date(), message));
    }


}
