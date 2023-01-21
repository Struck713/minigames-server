package com.noah.smg.hub;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class GameItemInventory implements Listener {

    private GameInventory gameInventory;
    private GameItems gameItem;
    private String inventoryName;
    private GameHandler gameHandler;
    private PlayerDataManager playerManager;
    private Inventory mainInventory;
    private BukkitTask task;

    public GameItemInventory(Hub hub, 
                             GameHandler gameHandler, 
                             PlayerDataManager playerManager,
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

            private ItemBuilder back = new ItemBuilder(Material.OAK_DOOR).name(ServerConstants.PRIMARY_COLOR + "Go Back");

            public void run() {

                mainInventory.setItem(8, back.build());

                List<GameLobby> gameLobbies = gameHandler.search(gameItem.getName());
                for (int j = 0; j < gameLobbies.size(); ++j) GameItemInventory.this.mainInventory.setItem(j, gameItem.getLobbyItem(gameHandler, j));
            }
        }.runTaskTimer(hub, 0L, 20L);
        hub.registerEvents(this);
    }

    public void openInventory(Player player) {
        player.openInventory(this.mainInventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        InventoryView view = event.getView();
        if (view == null) return;
        Inventory inventory = view.getTopInventory();
        if (inventory == null) return;

        String name = view.getTitle();
        if (name.equalsIgnoreCase(this.inventoryName)) {
            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();
            String itemName = ItemUtil.getName(clicked);
            if (itemName == null) return;

            if (itemName.equalsIgnoreCase("Go Back")) {
                gameInventory.openInventory(player);
                return;
            }

            int clickedSlot = event.getSlot();
            if (clickedSlot < 0) return;
            List<GameLobby> lobbies = this.gameHandler.search(this.gameItem.getName());
            if (lobbies.size() <= clickedSlot) return;
            PlayerData connectedPlayer = this.playerManager.getByPlayer(player);
            this.gameHandler.join(connectedPlayer, lobbies.get(clickedSlot));
        }
    }

    public GameItems getGameItem() {
        return this.gameItem;
    }
}
