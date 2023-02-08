package com.noah.smg.hub.inventory;

import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.menu.Button;
import com.noah.smg.menu.Menu;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.RewardsStats;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.util.Lang;
import com.noah.smg.util.TimeUtil;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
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

public class RewardsInventory extends Menu {

    public RewardsInventory(PlayerData playerData, StatisticsManager statisticsManager) {
        super(playerData, "Bubba The Slime", 27);
        RewardsStats rewardsStats = statisticsManager.getRewardStatistic(playerData);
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

        this.addButton(13, new Button(dailyRewardItem) {
            @Override
            public void click() {
                if (!rewardsStats.canGetDailyReward()) {
                    playerData.sendMessage(Lang.wrong("Bubba", "Please wait till tomorrow to claim this!"));
                    return;
                }

                playerData.setCoins(playerData.getCoins() + coins);
                LevelData data = playerData.getLevels();
                data.setExp(data.getExp() + exp);

                rewardsStats.setNextDailyReward();
                statisticsManager.setRewardStatistics(playerData, rewardsStats);

                playerData.sendMessage(Lang.get("Bubba", "Claimed daily reward! You received %s and %s!", Lang.number(coins, "coin"), exp + " exp"));
                playerData.toBukkit().closeInventory();
            }
        });

        this.create();
    }

}
