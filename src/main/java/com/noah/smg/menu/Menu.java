package com.noah.smg.menu;

import com.noah.smg.player.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;

public class Menu {

    private String name;
    private int size;
    private Map<Integer, Button> buttons;

    public Menu(String name, int size) {
        this.name = name;
        this.size = size;
        this.buttons = new HashMap<>();
    }

    public void create(PlayerData player) {
        MenuHolder holder = new MenuHolder(player, this);
        Inventory inventory = Bukkit.createInventory(holder, this.size, this.name);
        holder.setInventory(inventory);
        this.buttons.forEach((index, button) -> inventory.setItem(index, button.getItem()));

        player.toBukkit().openInventory(inventory);
    }

    public void click(int index) {
        if (!this.buttons.containsKey(index)) return;
        this.buttons.get(index).click();
    }

    public Menu addButton(int index, Button button) {
        this.buttons.put(index, button);
        return this;
    }

}