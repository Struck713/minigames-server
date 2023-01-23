package com.noah.smg.hub;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Bukkit;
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

public class GameInventory implements Listener {
    private GameHandler gameHandler;
    private PlayerDataManager playerManager;
    private Inventory mainInventory;
    private List<GameItemInventory> gameItemInventories;
    private BukkitTask task;

    public GameInventory(Hub hub, GameHandler gameHandler, PlayerDataManager playerManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.mainInventory = Bukkit.createInventory(null, 36, "Game Selector");
        this.gameItemInventories = new ArrayList<GameItemInventory>() {
            {
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameInventory.this, GameItems.TNTTAG));
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameInventory.this, GameItems.MAZE_RUNNER));
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameInventory.this, GameItems.GULAG));
                this.add(new GameItemInventory(hub, gameHandler, playerManager, GameInventory.this, GameItems.BOAT_RACE));
            }
        };
        this.task = new BukkitRunnable() {

            public void run() {
                ItemStack tntTagItem = GameItems.TNTTAG.getItem(gameHandler);
                GameInventory.this.mainInventory.setItem(12, tntTagItem);

                ItemStack gulagItem = GameItems.GULAG.getItem(gameHandler);
                GameInventory.this.mainInventory.setItem(13, gulagItem);

                ItemStack egghuntItem = GameItems.BOAT_RACE.getItem(gameHandler);
                GameInventory.this.mainInventory.setItem(14, egghuntItem);

                ItemStack mazeRunnerItem = GameItems.MAZE_RUNNER.getItem(gameHandler);
                GameInventory.this.mainInventory.setItem(22, mazeRunnerItem);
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
        InventoryView view = event.getView();
        if (view == null) return;
        Inventory inventory = view.getTopInventory();
        if (inventory == null) return;

        String name = view.getTitle();
        if (!name.equalsIgnoreCase("Game Selector")) return;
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
