package com.noah.mg.player;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.profile.PlayerProfile;

import java.time.Instant;
import java.time.LocalDateTime;

/** The head that sums a player up in a menu. */
public class PlayerHead {

    public static ItemStack create(SlimePlayer player, PlayerProfile profile, StatisticsManager.TimeStatistics timeStats) {
        Game game = player.getGame();
        SlimeLevel levels = player.getLevels();

        boolean online = player.isOnline();
        long lastOnline = timeStats.getLast();
        String gameLocation = ChatColor.BLUE + (game == null ? "In Hub" : "Playing " + game.getName()) + ChatColor.GRAY + ChatColor.ITALIC + " (Click to teleport)";
        String displayName = player.getRank().getDisplayName(profile.getName(), ChatColor.WHITE);
        String playTime = "   " + ChatColor.GRAY + TimeUtil.format(online ? timeStats.getCurrentOnline() : timeStats.getOnline(), ", \n   " + ChatColor.GRAY);
        String status = online ? ChatColor.GREEN + "NOW" : ChatColor.GRAY + TimeUtil.DEFAULT_FORMAT_12.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(lastOnline), ServerConstants.TIME_ZONE));

        return new ItemBuilder(Material.PLAYER_HEAD)
                .headOptions(profile)
                .name(displayName)
                .lore(
                        online ? gameLocation : ChatColor.RED + "Offline",
                        " ",
                        ChatColor.WHITE + "Coins: " + ServerConstants.PRIMARY_COLOR + Lang.groupNumber(player.getCoins()),
                        ChatColor.WHITE + "Level: " + ServerConstants.PRIMARY_COLOR + Lang.groupNumber(levels.getLevel()),
                        ChatColor.WHITE + "Experience: " + ServerConstants.PRIMARY_COLOR + levels,
                        " ",
                        ChatColor.WHITE + "Last Online: " + status,
                        ChatColor.WHITE + "Time Played:",
                        ChatColor.GRAY + playTime
                ).build();
    }

}
