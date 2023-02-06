package com.noah.smg.util;

import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class MenuBuilder implements Listener {

    public static class Menu {

        private Inventory inventory;
        private String name;
        private int size;
        private java.util.Map<Integer, Button> buttons;

        public Menu(String name, int size) {
            this.name = name;
            this.size = size;
            this.buttons = new HashMap<>();
        }

        public void create(PlayerData player) {
            this.inventory = Bukkit.createInventory(null, this.size, this.name);
            this.buttons.forEach((index, button) -> this.inventory.setItem(index, button.getItem(player)));
        }

        public void click(int index, PlayerData player) {
            if (!this.buttons.containsKey(index)) return;
            this.buttons.get(index).click(player);
        }

        public void addButton(int index, Button button) {
            this.buttons.put(index, button);
        }

    }

    public abstract class Button {

        private Consumer<PlayerData> clickHandler;

        public Button(Consumer clickHandler) {
            this.clickHandler = clickHandler;
        }

        public void click(PlayerData playerData) {
            this.clickHandler.accept(playerData);
        }

        public abstract ItemStack getItem(PlayerData playerData);
    }

    public class SimpleButton extends Button {

        private ItemStack item;

        public SimpleButton(ItemStack item, Consumer clickHandler) {
            super(clickHandler);
            this.item = item;
        }

        @Override
        public ItemStack getItem(PlayerData playerData) {
            return this.item;
        }
    }

    private PlayerManager playerManager;
    private List<Menu> menus;
    private Map<PlayerData, Menu> open;

    public MenuBuilder(PlayerManager playerManager, List<Menu> menus) {
        this.playerManager = playerManager;
        this.menus = menus;
        this.open = new HashMap<>();
    }


    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        Player player = (Player) event.getWhoClicked();
        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) return;

        if (this.open.containsKey(playerData)) {
            event.setCancelled(true);

            Menu current = this.open.get(playerData);
            if (current == null) {
                this.open.remove(playerData);
                return;
            }

            int clicked = event.getSlot();


        }
    }

}
