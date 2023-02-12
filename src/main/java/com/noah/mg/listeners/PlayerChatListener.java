package com.noah.mg.listeners;

import com.noah.mg.game.GameLobby;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.LevelData;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Date;

public class PlayerChatListener implements Listener {

    private PlayerManager playerManager;
    private LogManager logManager;

    public PlayerChatListener(PlayerManager playerManager, LogManager logManager) {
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

        if (sender.isGame()) {
            GameLobby lobby = sender.getGame().getLobby();
            for (PlayerData data : lobby.getGame().getPlayers()) data.sendMessage(format);
            return;
        }

        for (PlayerData playerData : this.playerManager.getPlayers()) {
            if (playerData.isGame()) continue;
            playerData.sendMessage(format);
        }
    }


}
