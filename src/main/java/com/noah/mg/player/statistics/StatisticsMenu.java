package com.noah.mg.player.statistics;

import com.noah.mg.ServerConstants;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.KitRepository.OwnedKits;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.kit.OwnedKitManager;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.item.ItemBuilder;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

public class StatisticsMenu extends Menu {

    private static final String SPACER = StringUtils.repeat(" ", 5);

    public StatisticsMenu(SlimePlayer playerData, StatisticsManager statisticsManager, OwnedKitManager ownedKitManager, DatabaseExecutor database) {
        super(playerData, "My Profile", 45);

        UUID uuid = playerData.getUUID();
        database.prepare("load the statistics of " + uuid,
                // Logins wait for the same queue, so nothing is read for a menu that is closed by now.
                () -> this.isDestroyed() ? null : load(uuid, statisticsManager, ownedKitManager)).then(
                profile -> {
                    if (this.isDestroyed() || !playerData.isOnline()) return;
                    this.draw(playerData, profile);
                },
                () -> playerData.sendMessage(Lang.wrong("Profile", "Your statistics could not be loaded.")));

        this.open();
    }

    /** Runs on the database thread. */
    private static Profile load(UUID uuid, StatisticsManager statisticsManager, OwnedKitManager ownedKitManager) {
        List<GameSummary> games = Arrays.stream(GameItems.values())
                .map(item -> new GameSummary(
                        item,
                        statisticsManager.findGameStatistics(uuid, item.getName()).now(),
                        ownedKitManager.find(uuid, item.getName()).now()))
                .toList();
        return new Profile(games, statisticsManager.findTimeStatistics(uuid).now());
    }

    private void draw(SlimePlayer playerData, Profile profile) {
        List<GameSummary> games = profile.games();
        IntStream.range(0, games.size())
                .forEach(position -> this.addGameButton(position, games.get(position)));

        int totalGamesPlayed = games.stream().mapToInt(game -> game.statistics().getPlayed()).sum();
        this.addButton(44,
                new ItemBuilder(Material.PLAYER_HEAD)
                        .headOptions(playerData.toBukkit())
                        .name(ServerConstants.PRIMARY_COLOR + "Your Stats")
                        .lore(
                                ChatColor.GRAY + "Total games played: " + ChatColor.WHITE + totalGamesPlayed + " games",
                                ChatColor.GRAY + "Online time:",
                                ChatColor.WHITE + SPACER + TimeUtil.format(profile.timeStatistics().getCurrentOnline(), ", \n" + ChatColor.WHITE + SPACER))
                        .build(),
                Menu.EMPTY
        );
    }

    private void addGameButton(int position, GameSummary game) {
        GameItems item = game.game();
        StatisticsManager.GameStatistics stats = game.statistics();
        OwnedKits kits = game.kits();
        // seven to a row, leaving the border empty
        this.addButton(10 + position / 7 * 9 + position % 7,
                new ItemBuilder(item.getMaterial())
                        .name(ServerConstants.PRIMARY_COLOR + item.getName())
                        .lore(
                                ChatColor.GRAY + "Games Played: " + ChatColor.WHITE + stats.getPlayed(),
                                " ",
                                ChatColor.GRAY + "Wins: " + ChatColor.WHITE + stats.getWon() + ChatColor.GRAY + " (" + Lang.NUMBER_FORMAT.format(stats.getWinPercentage()) + "%)",
                                ChatColor.GRAY + "Losses: " + ChatColor.WHITE + stats.getLosses() + ChatColor.GRAY + " (" + Lang.NUMBER_FORMAT.format(stats.getLosePercentage()) + "%)",
                                " ",
                                " ",
                                ChatColor.GRAY + "Default Kit: " + ChatColor.WHITE + (kits.defaultKit() == null ? "None" : kits.defaultKit()),
                                ChatColor.GRAY + "Kits: " + ChatColor.WHITE + Lang.list(kits.owned()),
                                " "
                        ).build(),
                Menu.EMPTY
        );
    }

    private record GameSummary(GameItems game, StatisticsManager.GameStatistics statistics, OwnedKits kits) { }

    private record Profile(List<GameSummary> games, StatisticsManager.TimeStatistics timeStatistics) { }

}
