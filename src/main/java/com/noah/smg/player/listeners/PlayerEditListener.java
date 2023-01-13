package com.noah.smg.player.listeners;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.PlayerDataManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;

public class PlayerEditListener implements Listener {
    private PlayerDataManager playerManager;

    public PlayerEditListener(final PlayerDataManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onBreak(final BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final PlayerData playerData = this.playerManager.getByPlayer(player);
        event.setCancelled(!playerData.getFlag(PlayerData.Flags.EDIT));
    }

    @EventHandler
    public void onPlace(final BlockPlaceEvent event) {
        final Player player = event.getPlayer();
        final PlayerData playerData = this.playerManager.getByPlayer(player);
        event.setCancelled(!playerData.getFlag(PlayerData.Flags.EDIT));
    }

    @EventHandler
    public void onTrample(final EntityChangeBlockEvent event) {
        if (event.getBlock().getType() == Material.FARMLAND) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onVillagerOpen(final InventoryOpenEvent event) {
        final Player player = (Player) event.getPlayer();
        final PlayerData playerData = this.playerManager.getByPlayer(player);
        if (event.getInventory().getType() == InventoryType.MERCHANT) {
            event.setCancelled(!playerData.getFlag(PlayerData.Flags.EDIT));
        }
    }

    //color signs
    @EventHandler
    public void onSignEdit(SignChangeEvent event) {
        String[] lines = event.getLines();
        for (int i = 0; i<lines.length; i++) {
            event.setLine(i, ChatColor.translateAlternateColorCodes('&', lines[i]));
        }
    }

}
