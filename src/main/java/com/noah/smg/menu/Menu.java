package com.noah.smg.menu;

import com.noah.smg.player.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Menu {

    private PlayerData player;
    private Inventory inventory;
    private Map<Integer, Button> buttons;

    public Menu(PlayerData player, String name, int size) {
        this.player = player;

        MenuHolder holder = new MenuHolder(player, this);
        this.inventory = Bukkit.createInventory(holder, size, name);
        holder.setInventory(this.inventory);

        this.buttons = new HashMap<>();
    }

    public void create() {
        this.buttons.forEach((index, button) -> inventory.setItem(index, button.getItem()));
        this.player.toBukkit().openInventory(inventory);
    }

    public void click(int index) {
        if (!this.buttons.containsKey(index)) return;
        this.buttons.get(index).click();
    }

    public Menu addButton(int index, Button button) {
        this.buttons.put(index, button);
        return this;
    }

    public void destroy() {
        this.player = null;
        this.buttons.clear();
        this.buttons = null;
        this.inventory = null;
    }

}