package com.noah.mg.menu;

import com.noah.mg.player.SlimePlayer;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class MenuHolder implements InventoryHolder {

    private SlimePlayer viewer;
    private Menu menu;
    private Inventory inventory;

    public MenuHolder(SlimePlayer viewer, Menu menu) {
        this(viewer, menu, null);
    }

    public MenuHolder(SlimePlayer viewer, Menu menu, Inventory inventory) {
        this.viewer = viewer;
        this.menu = menu;
        this.inventory = inventory;
    }

    public SlimePlayer getViewer() {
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
