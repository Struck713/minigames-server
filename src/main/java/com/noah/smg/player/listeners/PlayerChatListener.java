package com.noah.smg.player.listeners;

import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import com.noah.smg.player.manager.chat.ChatManager;
import com.noah.smg.player.manager.level.LevelManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class PlayerChatListener implements Listener {

    private GameHandler gameHandler;
    private PlayerManager playerManager;
    private ChatManager chatManager;

    public PlayerChatListener(GameHandler gameHandler, PlayerManager playerManager, ChatManager chatManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.chatManager = chatManager;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        event.setCancelled(true);

        Player player = event.getPlayer();
        String message = event.getMessage();
        ConnectedPlayer sender = this.playerManager.getByPlayer(player);
        LevelManager levelManager = sender.getLevelManager();

        String level = ChatColor.GOLD.toString() + levelManager.getLevel();
        String format = 
                level + " " + sender.getDisplayName(ChatColor.GRAY) + ChatColor.WHITE + " " + message;;

        if (!sender.isGame()) {
            for (ConnectedPlayer recievers : this.playerManager.getConnectedPlayers()) {
                Player bukkitPlayer = recievers.getPlayer();
                if (recievers.isGame()) {
                    continue;
                }

                bukkitPlayer.sendMessage(format);
            }
            chatManager.log(player.getUniqueId(), System.currentTimeMillis(), message);
            return;
        }

        GameLobby lobby = gameHandler.getLobby(sender);
        if (lobby == null) {
            return;
        }
        for (ConnectedPlayer recievers : lobby.getGame().getPlayers()) {
            recievers.getPlayer().sendMessage(format);
        }
        chatManager.log(player.getUniqueId(), System.currentTimeMillis(), message);
    }


}
