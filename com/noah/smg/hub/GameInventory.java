package com.noah.smg.hub;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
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
import java.util.List;

public class GameInventory implements Listener {
    private GameHandler gameHandler;
    private PlayerManager playerManager;
    private Inventory mainInventory;
    private List<GameItemInventory> gameItemInventories;
    private BukkitTask task;

    public GameInventory(final Hub hub, final GameHandler gameHandler, final PlayerManager playerManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.mainInventory = Bukkit.createInventory(null, 27, "Game Selector");
        this.gameItemInventories = new ArrayList<GameItemInventory>() {
            {
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameItems.TNTTAG));
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameItems.MAZE_RUNNER));
            }
        };
        this.task = new BukkitRunnable() {
            final ItemBuilder ib = new ItemBuilder(Material.WHITE_STAINED_GLASS_PANE).name(" ");

            public void run() {
                final ItemStack tntTag = GameItems.TNTTAG.getItem(gameHandler);
                final ItemStack mazeRunner = GameItems.MAZE_RUNNER.getItem(gameHandler);
                for (int i = 0; i < 27; ++i) {
                    GameInventory.this.mainInventory.setItem(i, this.ib.type(RandomUtil.getRandomPane()).build());
                }
                GameInventory.this.mainInventory.setItem(12, tntTag);
                GameInventory.this.mainInventory.setItem(14, mazeRunner);
            }
        }.runTaskTimer(hub, 0L, 5L);
        hub.registerEvents( this);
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
        if (name.equalsIgnoreCase("Game Selector")) {
            for (final GameItemInventory gameItemInventory : this.gameItemInventories) {
                if (gameItemInventory.getGameItem().getName().equalsIgnoreCase(itemName)) {
                    gameItemInventory.openInventory(player);
                    break;
                }
            }
            event.setCancelled(true);
        }
    }
}
