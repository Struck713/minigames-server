package com.noah.mg.menu;

import com.noah.mg.player.SlimePlayer;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Menu {

    public static final Consumer<ClickType> EMPTY = type -> {};

    private SlimePlayer player;
    private Inventory inventory;
    private Map<Integer, Consumer<ClickType>> buttons;
    private Runnable render;

    public Menu(SlimePlayer player, String name, int size) {
        this.player = player;

        MenuHolder holder = new MenuHolder(player, this);
        this.inventory = Bukkit.createInventory(holder, size, name);
        holder.setInventory(this.inventory);

        this.buttons = new HashMap<>();
    }

    public void open() {
        if (this.player == null) return;
        this.player.toBukkit().openInventory(this.inventory);
    }

    public void click(int index, ClickType type) {
        if (!this.buttons.containsKey(index)) return;
        this.buttons.get(index).accept(type);
    }

    public Menu addButton(int index, ItemStack itemStack) {
        return this.addButton(index, itemStack, Menu.EMPTY);
    }

    public Menu addButton(int index, ItemStack itemStack, Consumer<ClickType> clickable) {
        if (this.inventory == null) return this;
        if (!clickable.equals(EMPTY)) this.buttons.put(index, clickable);
        //this.player.sendMessage(!itemStack.hasItemMeta() ? "NO ITEM META" : (!itemStack.getItemMeta().hasDisplayName() ? "NO DISPLAY NAME" : itemStack.getItemMeta().getDisplayName()));
        this.inventory.setItem(index, itemStack);
        return this;
    }

    public void setRender(Runnable render) {
        this.render = render;
    }

    public void render() {
        if (this.render == null) throw new RuntimeException("There is nothing to render.");
        if (this.inventory == null) return; // cant render a null inventory!
        this.render.run();
    }

    public void close() {
        if (this.player == null) return; // already destroyed
        this.player.toBukkit().closeInventory();
    }

    protected void reset() {
        this.inventory.clear();
        this.buttons.clear();
    }

    /** True once closed, after which buttons can no longer be added. */
    protected boolean isDestroyed() {
        return this.inventory == null;
    }

    public void destroy() {
        this.player = null;
        this.buttons.clear();
        this.buttons = null;
        this.inventory = null;
    }
}