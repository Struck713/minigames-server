package com.noah.smg.player.listeners;

import com.noah.smg.hub.GameInventory;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class PlayerItemListener implements Listener {

    private PlayerManager playerManager;
    private GameInventory gameInventory;

    public PlayerItemListener(PlayerManager playerManager, GameInventory gameInventory) {
        this.playerManager = playerManager;
        this.gameInventory = gameInventory;
    }

    @EventHandler
    public void onItemClick(PlayerInteractEvent event) {
        ItemStack hand = event.getItem();
        Player player = event.getPlayer();
        ConnectedPlayer connectedPlayer = playerManager.getByPlayer(player);
        if (hand != null) {
            ItemMeta meta = hand.getItemMeta();
            if (meta != null && meta.hasDisplayName()) {
                String stripColor;
                String name = stripColor = ChatColor.stripColor(meta.getDisplayName());
                switch (stripColor) {
                    case "Game Selector": {
                        this.gameInventory.openInventory(player);
                        break;
                    }
                }
                event.setCancelled(!connectedPlayer.isEdit());
            }
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ConnectedPlayer connectedPlayer = playerManager.getByPlayer(player);
        event.setCancelled(!connectedPlayer.isEdit());
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        final Player player = (Player) event.getWhoClicked();
        ConnectedPlayer connectedPlayer = playerManager.getByPlayer(player);
        final Inventory inventory = event.getClickedInventory();
        if (inventory == null) {
            return;
        }
        if (inventory != player.getInventory()) {
            return;
        }
        event.setCancelled(!connectedPlayer.isEdit());
    }


}
