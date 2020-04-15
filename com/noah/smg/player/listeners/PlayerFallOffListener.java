package com.noah.smg.player.listeners;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import com.noah.smg.util.ServerConstants;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerFallOffListener implements Listener {

    private PlayerManager playerManager;

    public PlayerFallOffListener(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!(event.getTo().getY() < 10)) {
            return;
        }
        Player player = event.getPlayer();
        ConnectedPlayer connectedPlayer = playerManager.getByPlayer(player);
        if (connectedPlayer.isGame()) {
            return;
        }
        player.teleport(ServerConstants.getSpawnLocation());
    }

}
