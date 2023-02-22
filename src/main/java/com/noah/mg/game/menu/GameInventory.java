package com.noah.mg.game.menu;

import com.noah.mg.Hub;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.GameManager;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class GameInventory implements Listener {

    private Inventory inventory;
    private List<GameItemInventory> gameItemInventories;

    public GameInventory(Hub hub, GameManager gameManager, PlayerManager playerManager) {
        this.inventory = Bukkit.createInventory(null, 45, "Game Selector");

        this.gameItemInventories = new ArrayList<>();
        GameItems.all(item -> gameItemInventories.add(new GameItemInventory(hub, this, item, gameManager, playerManager)));

        new BukkitRunnable() {

            public void run() {
                inventory.setItem(12, GameItems.TNTTAG.getItem(gameManager));
                //inventory.setItem(13, GameItems.BOAT_RACE.getItem(gameManager));
                inventory.setItem(14, GameItems.DOGFIGHT.getItem(gameManager));
                inventory.setItem(21, GameItems.ZOMBIE_SURVIVAL.getItem(gameManager));
                inventory.setItem(23, GameItems.MURDER_MYSTERY.getItem(gameManager));
                inventory.setItem(30, GameItems.INTO_THE_DARKNESS.getItem(gameManager));
                inventory.setItem(31, GameItems.ICE_BALL.getItem(gameManager));
                inventory.setItem(32, GameItems.MICRO_ARCADE.getItem(gameManager));

                gameItemInventories.forEach(GameItemInventory::update);
            }
        }.runTaskTimer(hub, 0L, 20L);
        hub.registerEvents( this);
    }

    public void openInventory(Player player) {
        player.openInventory(this.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;

        if (!inventory.equals(this.inventory)) return;
        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        String itemName = ItemUtil.getName(clicked);
        if (itemName == null) return;

        GameItemInventory gameInventory = this.gameItemInventories.stream()
                .filter(inv -> inv.getGameItem().getName().equalsIgnoreCase(itemName))
                .findFirst()
                .orElse(null);
        if (gameInventory == null) return;
        gameInventory.openInventory(player);
    }

    public GameItemInventory getGameItemInventory(GameItems gameItems) {
        return this.gameItemInventories.stream()
                .filter(gameItemInventory -> gameItemInventory.getGameItem() == gameItems)
                .findFirst()
                .orElse(null);
    }

}
