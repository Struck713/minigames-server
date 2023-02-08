package com.noah.smg.hub.inventory;

import com.noah.smg.Hub;
import com.noah.smg.game.GameManager;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.util.item.ItemUtil;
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
        this.inventory = Bukkit.createInventory(null, 36, "Game Selector");

        this.gameItemInventories = new ArrayList<>();
        this.gameItemInventories.add(new GameItemInventory(hub, this, GameItems.TNTTAG, gameManager, playerManager));
        this.gameItemInventories.add(new GameItemInventory(hub, this, GameItems.ZOMBIE_SURVIVAL, gameManager, playerManager));
        this.gameItemInventories.add(new GameItemInventory(hub, this, GameItems.DOGFIGHT, gameManager, playerManager));
        this.gameItemInventories.add(new GameItemInventory(hub, this, GameItems.BOAT_RACE, gameManager, playerManager));

        new BukkitRunnable() {

            public void run() {
                ItemStack tntTagItem = GameItems.TNTTAG.getItem(gameManager);
                GameInventory.this.inventory.setItem(12, tntTagItem);

                ItemStack gulagItem = GameItems.DOGFIGHT.getItem(gameManager);
                GameInventory.this.inventory.setItem(13, gulagItem);

                ItemStack egghuntItem = GameItems.BOAT_RACE.getItem(gameManager);
                GameInventory.this.inventory.setItem(14, egghuntItem);

                ItemStack zombieSurvivalItem = GameItems.ZOMBIE_SURVIVAL.getItem(gameManager);
                GameInventory.this.inventory.setItem(22, zombieSurvivalItem);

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
