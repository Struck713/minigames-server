package com.noah.smg.player.listeners;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class PlayerChatListener implements Listener {
    private PlayerManager playerManager;

    public PlayerChatListener(final PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onChat(final AsyncPlayerChatEvent event) {
        event.setCancelled(true);
        final Player player = event.getPlayer();
        final String message = event.getMessage();
        final ConnectedPlayer sender = this.playerManager.getByPlayer(player);
        for (final ConnectedPlayer connectedPlayers : this.playerManager.getConnectedPlayers()) {
            final Player toSend = Bukkit.getPlayer(connectedPlayers.getUUID());
            toSend.sendMessage(sender.getDisplayName(ChatColor.GRAY) + ChatColor.WHITE + " " + message);
        }
    }
}
