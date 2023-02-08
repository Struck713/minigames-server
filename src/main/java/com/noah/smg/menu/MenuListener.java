package com.noah.smg.menu;

import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class MenuListener implements Listener {

    private PlayerManager playerManager;

    public MenuListener(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;

        InventoryHolder holder = inventory.getHolder();
        if (!(holder instanceof MenuHolder)) return;
        MenuHolder menuHolder = (MenuHolder) holder;
        PlayerData playerData = menuHolder.getViewer();
        if (playerData == null) return;

        event.setCancelled(true);
        Menu menu = menuHolder.getMenu();
        menu.click(event.getSlot(), event.getClick());
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();
        InventoryHolder holder = inventory.getHolder();
        if (!(holder instanceof MenuHolder)) return;

        MenuHolder menuHolder = (MenuHolder) holder;
        PlayerData playerData = menuHolder.getViewer();
        if (playerData == null) return;

        Menu menu = menuHolder.getMenu();
        menu.destroy();
    }

}
