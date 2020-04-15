package com.noah.smg.hub;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import com.noah.smg.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;

public class GameItemInventory implements Listener {

    private GameInventory gameInventory;
    private GameItems gameItem;
    private String inventoryName;
    private GameHandler gameHandler;
    private PlayerManager playerManager;
    private Inventory mainInventory;
    private BukkitTask task;

    public GameItemInventory(Hub hub, 
                             GameHandler gameHandler, 
                             PlayerManager playerManager,
                             GameInventory gameInventory,
                             GameItems gameItem) {
        this.inventoryName = "";
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.gameItem = gameItem;
        this.inventoryName = "Game Selector > " + gameItem.getName();
        this.mainInventory = Bukkit.createInventory(null, 9, this.inventoryName);
        this.gameInventory = gameInventory;
        this.task = new BukkitRunnable() {

            private ItemBuilder back = new ItemBuilder(Material.OAK_DOOR).name(ChatColor.YELLOW + "Go Back");

            public void run() {

                mainInventory.setItem(8, back.build());

                ArrayList<GameLobby> gameLobbies = gameHandler.search(gameItem.getName());
                for (int j = 0; j < gameLobbies.size(); ++j) {
                    GameItemInventory.this.mainInventory.setItem(j, gameItem.getLobbyItem(gameHandler, j));
                }
            }
        }.runTaskTimer(hub, 0L, 5L);
        hub.registerEvents(this);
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
        if (name.equalsIgnoreCase(this.inventoryName)) {
            event.setCancelled(true);
            if (itemName.equalsIgnoreCase("Go Back")) {
                gameInventory.openInventory(player);
                return;
            }
            int clickedSlot = event.getSlot();
            if (clickedSlot < 0) {
                return;
            }
            ArrayList<GameLobby> lobbies = this.gameHandler.search(this.gameItem.getName());
            if (lobbies.size() <= clickedSlot) {
                return;
            }
            ConnectedPlayer connectedPlayer = this.playerManager.getByPlayer(player);
            this.gameHandler.join(connectedPlayer, lobbies.get(clickedSlot));
        }
    }

    public GameItems getGameItem() {
        return this.gameItem;
    }
}
