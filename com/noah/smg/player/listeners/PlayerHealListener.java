package com.noah.smg.player.listeners;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;

public class PlayerHealListener implements Listener {
    private PlayerManager playerManager;

    public PlayerHealListener(final PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onFood(final FoodLevelChangeEvent event) {
        final Player player = (Player) event.getEntity();
        final ConnectedPlayer connectedPlayer = this.playerManager.getByPlayer(player);
        if (connectedPlayer.isFeed()) {
            event.setFoodLevel(20);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(final EntityDamageEvent event) {
        final Entity entity = event.getEntity();
        if (!(entity instanceof Player)) {
            return;
        }
        final Player player = (Player) entity;
        final ConnectedPlayer connectedPlayer = this.playerManager.getByPlayer(player);
        if (connectedPlayer.isHeal()) {
            event.setDamage(0.0);
            event.setCancelled(true);
        }
    }
}
