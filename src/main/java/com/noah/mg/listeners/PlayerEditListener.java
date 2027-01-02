package com.noah.mg.listeners;

import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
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
    private PlayerManager playerManager;

    public PlayerEditListener(final PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onBreak(final BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null || !playerData.isEdit()) event.setCancelled(true);
    }

    @EventHandler
    public void onPlace(final BlockPlaceEvent event) {
        final Player player = event.getPlayer();
        final SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null || !playerData.isEdit()) event.setCancelled(true);
    }

    @EventHandler
    public void onTrample(final EntityChangeBlockEvent event) {
        if (event.getBlock().getType() != Material.FARMLAND) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onVillagerOpen(final InventoryOpenEvent event) {
        final Player player = (Player) event.getPlayer();
        final SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (event.getInventory().getType() != InventoryType.MERCHANT) return;

        if (playerData == null || !playerData.isEdit()) event.setCancelled(true);
    }

    //color signs
    @EventHandler
    public void onSignEdit(SignChangeEvent event) {
        String[] lines = event.getLines();
        for (int i = 0; i<lines.length; i++) event.setLine(i, ChatColor.translateAlternateColorCodes('&', lines[i]));
    }

}
