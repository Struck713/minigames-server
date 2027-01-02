package com.noah.mg.menu;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class Menu {

    public static final Consumer<ClickType> EMPTY = type -> {};

    private static final int ROW_SIZE = 9;
    private static final int MAX_ROWS = 6;
    public static final int MAX_SIZE = MAX_ROWS * ROW_SIZE;

    /** Null once destroyed. Volatile because menus check that while they load off the main thread. */
    private volatile SlimePlayer player;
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

    /** @return the smallest inventory size that holds the buttons, up to {@link #MAX_SIZE}. */
    public static int sizeFor(int buttonCount) {
        return Math.clamp(Math.ceilDiv(buttonCount, ROW_SIZE), 1, MAX_ROWS) * ROW_SIZE;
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
        this.inventory.setItem(index, itemStack);
        return this;
    }

    /** Adds an arrow for each neighbour the page has. {@code openPage} is given the number of the page to show. */
    protected void addPageButtons(Page<?> page, int previousSlot, int nextSlot, IntConsumer openPage) {
        if (page.hasPrevious()) this.addButton(previousSlot, pageButton("Previous page"), type -> openPage.accept(page.number() - 1));
        if (page.hasNext()) this.addButton(nextSlot, pageButton("Next page"), type -> openPage.accept(page.number() + 1));
    }

    private static ItemStack pageButton(String name) {
        return new ItemBuilder(Material.ARROW).name(ServerConstants.PRIMARY_COLOR + name).build();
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
