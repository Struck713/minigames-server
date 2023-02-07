package com.noah.smg.menu;

import com.noah.smg.player.data.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class MenuHolder implements InventoryHolder {

    private PlayerData viewer;
    private Menu menu;
    private Inventory inventory;

    public MenuHolder(PlayerData viewer, Menu menu) {
        this(viewer, menu, null);
    }

    public MenuHolder(PlayerData viewer, Menu menu, Inventory inventory) {
        this.viewer = viewer;
        this.menu = menu;
        this.inventory = inventory;
    }

    public PlayerData getViewer() {
        return this.viewer;
    }

    public Menu getMenu() {
        return this.menu;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return this.inventory;
    }
}
