package com.noah.smg.player.listeners;

import com.noah.smg.hub.GameInventory;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class PlayerHubListener implements Listener {

    private PlayerDataManager playerManager;
    private GameInventory gameInventory;

    public PlayerHubListener(PlayerDataManager playerManager, GameInventory gameInventory) {
        this.playerManager = playerManager;
        this.gameInventory = gameInventory;
    }

    @EventHandler
    public void onItemClick(PlayerInteractEvent event) {
        ItemStack hand = event.getItem();
        Player player = event.getPlayer();
        PlayerData playerData = playerManager.getByPlayer(player);
        if (playerData.getFlag(PlayerData.Flags.GAME)) return;

        String name = ItemUtil.getName(hand);
        if (name == null) return;
        switch (name) {
            case "Game Selector": this.gameInventory.openInventory(player); break;
        }

        event.setCancelled(!playerData.getFlag(PlayerData.Flags.EDIT));
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = playerManager.getByPlayer(player);
        if (playerData.getFlag(PlayerData.Flags.GAME)) return;

        event.setCancelled(!playerData.getFlag(PlayerData.Flags.EDIT));
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        final Player player = (Player) event.getWhoClicked();
        PlayerData playerData = playerManager.getByPlayer(player);
        if (playerData.getFlag(PlayerData.Flags.GAME)) return;

        final Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        if (inventory != player.getInventory()) return;

        event.setCancelled(!playerData.getFlag(PlayerData.Flags.EDIT));
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent event) {
        final Player player = (Player) event.getEntity();
        final PlayerData playerData = this.playerManager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.FEED)) return;

        event.setFoodLevel(20);
        event.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) return;

        Player player = (Player) entity;
        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.HEAL)) return;

        event.setDamage(0.0);
        event.setCancelled(true);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        if (!(to.getY() < 10)) return;

        Player player = event.getPlayer();
        PlayerData playerData = playerManager.getByPlayer(player);
        if (playerData.getFlag(PlayerData.Flags.GAME)) return;
        player.teleport(ServerConstants.getSpawnLocation());
    }

    @EventHandler
    public void onExplode(ExplosionPrimeEvent event) {
        event.setCancelled(true);
    }

}
