package com.noah.smg.player.listeners;

import com.noah.smg.game.GameManager;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.log.LogData;
import com.noah.smg.player.log.LogManager;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Date;

public class PlayerChatListener implements Listener {

    private GameManager gameManager;
    private PlayerManager playerManager;
    private LogManager logManager;

    public PlayerChatListener(GameManager gameManager, PlayerManager playerManager, LogManager logManager) {
        this.gameManager = gameManager;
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
        String format = level + " " + sender.getDisplayName(ChatColor.GRAY) + ChatColor.WHITE + " " + message;
        event.setCancelled(true);

        this.logManager.log(new LogData(player.getUniqueId(), new Date(), message));

        if (sender.getFlag(PlayerData.Flags.GAME)) {
            GameLobby lobby = this.gameManager.getLobby(sender);
            if (lobby == null) return;
            for (PlayerData data : lobby.getGame().getPlayers()) data.sendMessage(format);
            return;
        }

        for (PlayerData playerData : this.playerManager.getPlayers()) {
            if (playerData.getFlag(PlayerData.Flags.GAME)) continue;
            playerData.sendMessage(format);
        }
    }


}
