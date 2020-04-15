package com.noah.smg.hub;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.player.manager.PlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class GameInventory implements Listener {
    private GameHandler gameHandler;
    private PlayerManager playerManager;
    private Inventory mainInventory;
    private List<GameItemInventory> gameItemInventories;
    private BukkitTask task;

    public GameInventory(Hub hub, GameHandler gameHandler, PlayerManager playerManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.mainInventory = Bukkit.createInventory(null, 27, "Game Selector");
        this.gameItemInventories = new ArrayList<GameItemInventory>() {
            {
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameInventory.this, GameItems.TNTTAG));
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameInventory.this, GameItems.EGG_HUNT));
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameInventory.this, GameItems.GULAG));
            }
        };
        this.task = new BukkitRunnable() {

            public void run() {
                ItemStack tntTagItem = GameItems.TNTTAG.getItem(gameHandler);
                GameInventory.this.mainInventory.setItem(12, tntTagItem);

                ItemStack gulagItem = GameItems.GULAG.getItem(gameHandler);
                GameInventory.this.mainInventory.setItem(13, gulagItem);

                ItemStack egghuntItem = GameItems.EGG_HUNT.getItem(gameHandler);
                GameInventory.this.mainInventory.setItem(14, egghuntItem);
            }
        }.runTaskTimer(hub, 0L, 5L);
        hub.registerEvents( this);
    }

    public void openInventory(Player player) {
        player.openInventory(this.mainInventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventory = event.getClickedInventory();
        if (inventory == null) {
            return;
        }
        String name = inventory.getName();
        if (name == null) {
            return;
        }
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null) {
            return;
        }
        if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) {
            return;
        }
        String itemName = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
        if (name.equalsIgnoreCase("Game Selector")) {
            for (GameItemInventory gameItemInventory : this.gameItemInventories) {
                if (gameItemInventory.getGameItem().getName().equalsIgnoreCase(itemName)) {
                    gameItemInventory.openInventory(player);
                    break;
                }
            }
            event.setCancelled(true);
        }
    }
}
