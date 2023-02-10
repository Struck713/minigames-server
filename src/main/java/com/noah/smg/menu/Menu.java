package com.noah.smg.menu;

import com.noah.smg.player.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Menu {

    public static final Consumer<ClickType> EMPTY = type -> {};

    private PlayerData player;
    private Inventory inventory;
    private Map<Integer, Consumer<ClickType>> buttons;

    public Menu(PlayerData player, String name, int size) {
        this.player = player;

        MenuHolder holder = new MenuHolder(player, this);
        this.inventory = Bukkit.createInventory(holder, size, name);
        holder.setInventory(this.inventory);

        this.buttons = new HashMap<>();
    }

    public void open() {
        this.player.toBukkit().openInventory(inventory);
    }

    public void click(int index, ClickType type) {
        if (!this.buttons.containsKey(index)) return;
        this.buttons.get(index).accept(type);
    }

    public Menu addButton(int index, ItemStack itemStack) {
        return this.addButton(index, itemStack, Menu.EMPTY);
    }

    public Menu addButton(int index, ItemStack itemStack, Consumer<ClickType> clickable) {
        this.inventory.setItem(index, itemStack);
        this.buttons.put(index, clickable);
        return this;
    }

    protected void close() {
        if (this.player == null) return; // already destroyed
        this.player.toBukkit().closeInventory();
    }

    protected void reset() {
        this.inventory.clear();
        this.buttons.clear();
    }

    public void destroy() {
        this.player = null;
        this.buttons.clear();
        this.buttons = null;
        this.inventory = null;
    }
}