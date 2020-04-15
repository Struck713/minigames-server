package com.noah.smg.util.inventory;

import com.noah.smg.Hub;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import com.noah.smg.util.inventory.button.Button;
import com.noah.smg.util.inventory.button.ButtonClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.function.Consumer;

public class InventoryBuilder implements Listener {
    private Hub plugin;
    private PlayerManager playerManager;
    private Inventory inventory;
    private ArrayList<Button> buttons;

    public InventoryBuilder(final Hub plugin, final PlayerManager playerManager, final String inventoryName, final int slots) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.inventory = Bukkit.createInventory((InventoryHolder) null, slots, inventoryName);
        this.buttons = new ArrayList<Button>();
        plugin.registerEvents((Listener) this);
    }

    public InventoryBuilder addButton(final Button button, final Consumer<ButtonClickEvent> callback) {
        button.setCallback(callback);
        this.buttons.add(button);
        return this;
    }

    public InventoryBuilder setButton(final Button button, final Consumer<ButtonClickEvent> callback) {
        button.setCallback(callback);
        if (this.buttons.stream().noneMatch(b -> b.getSlot() == button.getSlot())) {
            this.addButton(button, callback);
            return this;
        }
        int i = 0;
        for (final Button all : this.buttons) {
            if (all.getSlot() == button.getSlot()) {
                break;
            }
            ++i;
        }
        this.buttons.set(i, button);
        return this;
    }

    public Button getBySlot(final int slot) {
        for (final Button button : this.buttons) {
            if (button.getSlot() == slot) {
                return button;
            }
        }
        return null;
    }

    public Inventory build() {
        for (final Button button : this.buttons) {
            this.inventory.setItem(button.getSlot(), button.getItem().build());
        }
        return this.inventory;
    }

    public void open(final ConnectedPlayer connectedPlayer) {
        connectedPlayer.getPlayer().openInventory(this.inventory);
    }

    public void destroy() {
        HandlerList.unregisterAll((Listener) this);
        this.buttons.clear();
        this.buttons = null;
        this.plugin = null;
        this.inventory = null;
    }

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent event) {
        final ConnectedPlayer player = this.playerManager.getByPlayer((Player) event.getWhoClicked());
        final ClickType type = event.getClick();
        final ItemStack clicked = event.getCurrentItem();
        final Inventory inventory = event.getClickedInventory();
        if (player == null || inventory == null || clicked == null || type == null) {
            return;
        }
        if (!inventory.equals(this.inventory)) {
            return;
        }
        event.setCancelled(true);
        if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) {
            return;
        }
        final Button button = this.getBySlot(event.getSlot());
        if (button == null) {
            return;
        }
        button.getCallback().accept(new ButtonClickEvent(this, button, type, player));
    }

    @EventHandler
    public void onClose(final InventoryCloseEvent event) {
        final Inventory inventory = event.getInventory();
        if (inventory == null || !inventory.equals(this.inventory)) {
            return;
        }
        this.destroy();
    }
}
