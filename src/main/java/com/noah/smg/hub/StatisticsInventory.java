package com.noah.smg.hub;

import com.noah.smg.Hub;
import com.noah.smg.game.map.Map;
import com.noah.smg.hub.pets.Pet;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.GameStats;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.player.statistics.TimeStats;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.TimeUtil;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class StatisticsInventory implements Listener {

    private static final String SPACER = StringUtils.repeat(" ", 5);
    private static final NumberFormat NUMBER_FORMAT = new DecimalFormat("#.##");

    private PlayerData playerData;
    private Inventory inventory;

    public StatisticsInventory(Hub hub, PlayerData playerData, StatisticsManager statisticsManager) {
        this.playerData = playerData;
        this.inventory = Bukkit.createInventory(null, 9, "My Profile");
        hub.registerEvents(this);

        int index = 0;
        int totalGamesPlayed = 0;
        for (GameItems item : GameItems.values()) {
            String name = item.getName();
            GameStats stats = statisticsManager.getGameStatistic(playerData, name);

            List<String> kits = stats.getKits();
            String kitNames = makeKitList(kits);
            this.inventory.setItem(
                    index,
                    new ItemBuilder(item.getMaterial())
                            .name(ServerConstants.PRIMARY_COLOR + name)
                            .lore(
                                  ChatColor.GRAY + "Games Played: " + ChatColor.WHITE + stats.getPlayed(),
                                  " ",
                                  ChatColor.GRAY + "Wins: " + ChatColor.WHITE + stats.getWon() + ChatColor.GRAY + " (" + NUMBER_FORMAT.format(stats.getWinPercentage()) + "%)",
                                  ChatColor.GRAY + "Losses: " + ChatColor.WHITE + stats.getLosses() + ChatColor.GRAY + " (" + NUMBER_FORMAT.format(stats.getLosePercentage()) + "%)",
                                  " ",
                                  ChatColor.GRAY + "Kits: " + ChatColor.WHITE + kitNames,
                                  " "
                            ).build()
            );
            totalGamesPlayed += stats.getPlayed();
            index++;
        }

        TimeStats timeStats = statisticsManager.getTimeStatistic(playerData);
        this.inventory.setItem(8, new ItemBuilder(Material.PLAYER_HEAD)
                .headOptions(this.playerData.toBukkit())
                .name(ServerConstants.PRIMARY_COLOR + "Your Stats")
                .lore(ChatColor.GRAY + "Total games played: " + ChatColor.WHITE + totalGamesPlayed + " games\n" +
                        ChatColor.GRAY + "Online time: \n" +
                        ChatColor.WHITE + SPACER + TimeUtil.format(timeStats.getCurrentOnline(), ", \n" + ChatColor.WHITE + SPACER) +
                        "\n")
                .build());

        this.playerData.toBukkit().openInventory(this.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        if (inventory.equals(this.inventory)) {
            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();
            String itemName = ItemUtil.getName(clicked);
            if (itemName == null) return;

//            Player bukkitPlayer = playerData.toBukkit();
//            Kit kit = kitManager.getKitByName(itemName);
//            if (kitManager.select(playerData, kit)) bukkitPlayer.sendMessage(Lang.get("Kit", "Selected the kit, " + ChatColor.WHITE + kit.getName() + ChatColor.GRAY + "."));
//            else bukkitPlayer.sendMessage(Lang.get("Kit", "You already selected " + ChatColor.WHITE + kit.getName() + ChatColor.GRAY + "!"));
//            bukkitPlayer.closeInventory();
        }
    }

    @EventHandler
    public void onClick(InventoryCloseEvent event) { //destroy on close
        final Inventory inventory = event.getInventory();
        if (!inventory.equals(this.inventory)) return;

        this.inventory = null;
        this.playerData = null;
        HandlerList.unregisterAll(this);
    }

    private String makeKitList(List<String> kits) {
        if (kits == null || kits.isEmpty()) return "None";
        StringBuilder builder = new StringBuilder("\n");
        kits.stream()
                .map(kitName -> ChatColor.GRAY + " - " + ChatColor.WHITE + kitName + "\n")
                .forEach(builder::append);
        return builder.toString();
    }

}