package com.noah.mg.menu.menus;

import com.noah.mg.ServerConstants;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class RewardsMenu extends Menu {

    public RewardsMenu(SlimePlayer playerData, StatisticsManager statisticsManager) {
        super(playerData, "Bubba The Slime", 27);
        this.open();

        UUID uuid = playerData.getUUID();
        statisticsManager.getDatabase().call("load the rewards of " + uuid,
                () -> statisticsManager.getRewardStatistic(uuid),
                rewardsStats -> this.addDailyReward(playerData, statisticsManager, rewardsStats),
                failure -> playerData.sendMessage(Lang.wrong("Bubba", "Your rewards could not be loaded.")));
    }

    private void addDailyReward(SlimePlayer playerData, StatisticsManager statisticsManager,
                                StatisticsManager.RewardsStatistics rewardsStats) {
        long compute = rewardsStats.getNextDailyReward() - System.currentTimeMillis();
        int dailyRewardStreak = rewardsStats.getStreakDailyReward();
        int dailyRewardBonus = (dailyRewardStreak != 0 ? (dailyRewardStreak * 5) : 1);
        boolean dailyReward = rewardsStats.canGetDailyReward();

        double bonusPercent = (dailyRewardBonus / 100D);
        int coins = 1000 + (int) (1000 * bonusPercent);
        int exp = 10 + (int) (10 * bonusPercent);

        Material material = dailyReward ? Material.CHEST_MINECART : Material.MINECART;
        String streakBonus = (dailyRewardStreak != 0 ? "+" + dailyRewardBonus + "% (" + Lang.number(dailyRewardStreak, "day") + ")" : "None");
        String claimString = ChatColor.GRAY + (dailyReward ? "Click to claim!" : "You can claim this in " + ChatColor.WHITE + TimeUtil.format(compute) + ChatColor.WHITE + "!");

        ItemStack dailyRewardItem = new ItemBuilder(material)
                .name(ServerConstants.PRIMARY_COLOR + "Daily Reward")
                .lore(ChatColor.GRAY + "Claim this to get:",
                        ServerConstants.PRIMARY_COLOR + "   +1000 coins",
                        ServerConstants.PRIMARY_COLOR + "   +10 XP",
                        "",
                        ChatColor.GRAY + "Bonuses:",
                        "   " + ServerConstants.PRIMARY_COLOR + streakBonus,
                        "",
                        claimString)
                .build();

        this.addButton(13, dailyRewardItem, type -> {
                if (!rewardsStats.canGetDailyReward()) {
                    playerData.sendMessage(Lang.wrong("Bubba", "Please wait till tomorrow to claim this!"));
                    return;
                }

                RewardsMenu.this.close();
                statisticsManager.claimDailyReward(playerData, rewardsStats, coins, () -> {
                    playerData.sendMessage(Lang.get("Bubba", "Claimed daily reward! You received %s and %s!", Lang.number(coins, "coin"), exp + " exp"));
                    playerData.addExperience(exp);
                }, () -> playerData.sendMessage(Lang.wrong("Bubba", "Your reward could not be claimed.")));
        });
    }

}
