package com.noah.mg.menu.menus;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameItems;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.KitManager;
import com.noah.mg.player.StatisticsManager;
import com.noah.mg.util.AsyncUtil;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.item.ItemBuilder;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.List;

public class StatisticsMenu extends Menu {

    private static final String SPACER = StringUtils.repeat(" ", 5);

    public StatisticsMenu(Hub plugin, SlimePlayer playerData, StatisticsManager statisticsManager, KitManager playerKitManager) {
        super(playerData, "My Profile", 45);

        AsyncUtil.runAsync(plugin, () -> {
            int index = 10;
            int totalGamesPlayed = 0;
            for (GameItems item : GameItems.values()) {
                StatisticsManager.GameStatistics stats = statisticsManager.getGameStatistic(playerData, item.getName());
                Pair<String, List<String>> kits = playerKitManager.load(playerData, item.getName());
                this.addButton(index,
                        new ItemBuilder(item.getMaterial())
                                .name(ServerConstants.PRIMARY_COLOR + item.getName())
                                .lore(
                                        ChatColor.GRAY + "Games Played: " + ChatColor.WHITE + stats.getPlayed(),
                                        " ",
                                        ChatColor.GRAY + "Wins: " + ChatColor.WHITE + stats.getWon() + ChatColor.GRAY + " (" + Lang.NUMBER_FORMAT.format(stats.getWinPercentage()) + "%)",
                                        ChatColor.GRAY + "Losses: " + ChatColor.WHITE + stats.getLosses() + ChatColor.GRAY + " (" + Lang.NUMBER_FORMAT.format(stats.getLosePercentage()) + "%)",
                                        " ",
                                        " ",
                                        ChatColor.GRAY + "Default Kit: " + ChatColor.WHITE + (kits.getKey() == null ? "None" : kits.getKey()),
                                        ChatColor.GRAY + "Kits: " + ChatColor.WHITE + Lang.list(kits.getValue()),
                                        " "
                                ).build(),
                        Menu.EMPTY
                );
                totalGamesPlayed += stats.getPlayed();
                index += (index % 9 == 7 ? 3 : 1);
            }

            StatisticsManager.TimeStatistics timeStats = statisticsManager.getTimeStatistic(playerData);
            this.addButton(44,
                    new ItemBuilder(Material.PLAYER_HEAD)
                            .headOptions(playerData.toBukkit())
                            .name(ServerConstants.PRIMARY_COLOR + "Your Stats")
                            .lore(
                                    ChatColor.GRAY + "Total games played: " + ChatColor.WHITE + totalGamesPlayed + " games",
                                    ChatColor.GRAY + "Online time:",
                                    ChatColor.WHITE + SPACER + TimeUtil.format(timeStats.getCurrentOnline(), ", \n" + ChatColor.WHITE + SPACER))
                            .build(),
                    Menu.EMPTY
            );
        });

        this.open();
    }

}