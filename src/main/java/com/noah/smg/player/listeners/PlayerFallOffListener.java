package com.noah.smg.player.listeners;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.util.ServerConstants;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerFallOffListener implements Listener {

    private PlayerDataManager playerManager;

    public PlayerFallOffListener(PlayerDataManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!(event.getTo().getY() < 10)) {
            return;
        }
        Player player = event.getPlayer();
        PlayerData connectedPlayer = playerManager.getByPlayer(player);
        if (connectedPlayer.getFlag(PlayerData.Flags.GAME)) {
            return;
        }
        player.teleport(ServerConstants.getSpawnLocation());
    }

}
