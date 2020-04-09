package com.noah.smg.hub;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.util.ItemBuilder;
import com.noah.smg.util.RandomUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;

public class GameItemInventory implements Listener {
    private GameItems gameItem;
    private String inventoryName;
    private GameHandler gameHandler;
    private PlayerManager playerManager;
    private Inventory mainInventory;
    private BukkitTask task;

    public GameItemInventory(final Hub hub, final GameHandler gameHandler, final PlayerManager playerManager, final GameItems gameItem) {
        this.inventoryName = "";
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.gameItem = gameItem;
        this.inventoryName = "Game Selector > " + gameItem.getName();
        this.mainInventory = Bukkit.createInventory((InventoryHolder) null, 27, this.inventoryName);
        this.task = new BukkitRunnable() {
            final ItemBuilder ib = new ItemBuilder(Material.WHITE_STAINED_GLASS_PANE).name(" ");

            public void run() {
                for (int i = 0; i < 27; ++i) {
                    GameItemInventory.this.mainInventory.setItem(i, this.ib.type(RandomUtil.getRandomPane()).build());
                }
                final ArrayList<GameLobby> gameLobbies = gameHandler.search(gameItem.getName());
                for (int j = 0; j < gameLobbies.size(); ++j) {
                    GameItemInventory.this.mainInventory.setItem(j, gameItem.getLobbyItem(gameHandler, j));
                }
            }
        }.runTaskTimer((Plugin) hub, 0L, 5L);
        hub.registerEvents((Listener) this);
    }

    public void openInventory(final Player player) {
        player.openInventory(this.mainInventory);
    }

    @EventHandler
    public void onClick(final InventoryClickEvent event) {
        final Player player = (Player) event.getWhoClicked();
        final Inventory inventory = event.getClickedInventory();
        if (inventory == null) {
            return;
        }
        final String name = inventory.getName();
        if (name == null) {
            return;
        }
        final ItemStack clicked = event.getCurrentItem();
        if (clicked == null) {
            return;
        }
        if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) {
            return;
        }
        final String itemName = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
        if (name.equalsIgnoreCase(this.inventoryName)) {
            event.setCancelled(true);
            final int clickedSlot = event.getSlot();
            if (clickedSlot <= 0) {
                return;
            }
            final ArrayList<GameLobby> lobbies = this.gameHandler.search(this.gameItem.getName());
            if (lobbies.size() <= clickedSlot) {
                return;
            }
            final ConnectedPlayer connectedPlayer = this.playerManager.getByPlayer(player);
            this.gameHandler.join(connectedPlayer, lobbies.get(clickedSlot));
        }
    }

    public GameItems getGameItem() {
        return this.gameItem;
    }
}
