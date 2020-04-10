package com.noah.smg.player.listeners;

import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class PlayerChatListener implements Listener {

    private GameHandler gameHandler;
    private PlayerManager playerManager;

    public PlayerChatListener(GameHandler gameHandler, PlayerManager playerManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onChat(final AsyncPlayerChatEvent event) {
        event.setCancelled(true);

        final Player player = event.getPlayer();
        final String message = event.getMessage();
        final ConnectedPlayer sender = this.playerManager.getByPlayer(player);

        String format = sender.getDisplayName(ChatColor.GRAY) + ChatColor.WHITE + " " + message;;

        if (!sender.isGame()) {
            for (final ConnectedPlayer recievers : this.playerManager.getConnectedPlayers()) {
                Player bukkitPlayer = recievers.getPlayer();
                if (recievers.isGame()) {
                    continue;
                }

                bukkitPlayer.sendMessage(format);

            }
            return;
        }

        GameLobby lobby = gameHandler.getLobby(sender);
        if (lobby == null) {
            return;
        }
        for (ConnectedPlayer recievers : lobby.getGame().getPlayers()) {
            recievers.getPlayer().sendMessage(format);
        }
    }


}
