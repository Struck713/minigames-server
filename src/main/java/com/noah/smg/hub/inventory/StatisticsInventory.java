package com.noah.smg.hub.inventory;

import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.hub.GameItems;
import com.noah.smg.menu.Button;
import com.noah.smg.menu.Menu;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.GameStats;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.player.statistics.TimeStats;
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
import java.util.List;

public class StatisticsInventory extends Menu {

    public class GameStatButton extends Button {

        public GameStatButton(GameItems item, GameStats stats) {
            super(new ItemBuilder(item.getMaterial())
                    .name(ServerConstants.PRIMARY_COLOR + item.getName())
                    .lore(
                            ChatColor.GRAY + "Games Played: " + ChatColor.WHITE + stats.getPlayed(),
                            " ",
                            ChatColor.GRAY + "Wins: " + ChatColor.WHITE + stats.getWon() + ChatColor.GRAY + " (" + NUMBER_FORMAT.format(stats.getWinPercentage()) + "%)",
                            ChatColor.GRAY + "Losses: " + ChatColor.WHITE + stats.getLosses() + ChatColor.GRAY + " (" + NUMBER_FORMAT.format(stats.getLosePercentage()) + "%)",
                            " ",
                            ChatColor.GRAY + "Kits: " + ChatColor.WHITE + makeKitList(stats.getKits()),
                            " "
                    ).build());
        }

    }

    private static final String SPACER = StringUtils.repeat(" ", 5);
    private static final NumberFormat NUMBER_FORMAT = new DecimalFormat("#.##");

    public StatisticsInventory(PlayerData playerData, StatisticsManager statisticsManager) {
        super(playerData, "My Profile", 9);

        int index = 0;
        int totalGamesPlayed = 0;
        for (GameItems item : GameItems.values()) {
            GameStats stats = statisticsManager.getGameStatistic(playerData, item.getName());
            this.addButton(index, new GameStatButton(item, stats));
            totalGamesPlayed += stats.getPlayed();
            index++;
        }

        TimeStats timeStats = statisticsManager.getTimeStatistic(playerData);
        this.addButton(8, new Button(new ItemBuilder(Material.PLAYER_HEAD)
                .headOptions(playerData.toBukkit())
                .name(ServerConstants.PRIMARY_COLOR + "Your Stats")
                .lore(
                        ChatColor.GRAY + "Total games played: " + ChatColor.WHITE + totalGamesPlayed + " games",
                        ChatColor.GRAY + "Online time:",
                        ChatColor.WHITE + SPACER + TimeUtil.format(timeStats.getCurrentOnline(), ", \n" + ChatColor.WHITE + SPACER))
                .build())
        );

        this.create();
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