package com.noah.smg.player.listeners;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.PlayerDataManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;

public class PlayerHealListener implements Listener {
    private PlayerDataManager playerManager;

    public PlayerHealListener(final PlayerDataManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onFood(final FoodLevelChangeEvent event) {
        final Player player = (Player) event.getEntity();
        final PlayerData connectedPlayer = this.playerManager.getByPlayer(player);
        if (connectedPlayer.getFlag(PlayerData.Flags.FEED)) {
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
        final PlayerData connectedPlayer = this.playerManager.getByPlayer(player);
        if (connectedPlayer.getFlag(PlayerData.Flags.HEAL)) {
            event.setDamage(0.0);
            event.setCancelled(true);
        }
    }
}
