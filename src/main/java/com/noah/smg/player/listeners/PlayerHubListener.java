package com.noah.smg.player.listeners;

import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.hub.inventory.CosmeticsInventory;
import com.noah.smg.hub.inventory.GameInventory;
import com.noah.smg.hub.inventory.StatisticsInventory;
import com.noah.smg.hub.parkour.Parkour;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.util.Lang;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class PlayerHubListener implements Listener {

    private Hub plugin;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    private GameInventory gameInventory;

    public PlayerHubListener(Hub plugin, PlayerManager playerManager, StatisticsManager statisticsManager, GameInventory gameInventory) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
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
            case "Cosmetics": new CosmeticsInventory(this.plugin, playerData); break;
            case "Game Selector": this.gameInventory.openInventory(player); break;
            case "Friends": playerData.sendMessage(Lang.wrong("Friends", "This feature is currently unavailable.")); break;
            case "My Profile": new StatisticsInventory(this.plugin, playerData, this.statisticsManager); break;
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

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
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
//        System.out.println(playerData.getName() + ": ");
//        playerData.getFlags().forEach(flag -> System.out.println("   - " + flag.getName()));
        if (!playerData.getFlag(PlayerData.Flags.HEAL)) return;

        event.setDamage(0.0);
        event.setCancelled(true);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Player player = event.getPlayer();
        PlayerData playerData = playerManager.getByPlayer(player);
        if (playerData.getFlag(PlayerData.Flags.GAME)) return;

        int y = (int) to.getY();
        if (y < 10) {
            player.teleport(ServerConstants.getSpawnLocation());
            return;
        }

        Parkour parkour = playerData.getParkour();
        if (parkour == null) return;

        if (!(y < parkour.getLowBound())) return;
        player.teleport(playerData.getParkour().getLocation(player.getWorld()));
    }

    @EventHandler
    public void onLead(PlayerLeashEntityEvent event) {
        event.setCancelled(true);
    }

}
