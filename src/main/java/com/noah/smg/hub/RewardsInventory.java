package com.noah.smg.hub;

import com.noah.smg.Hub;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.GameStats;
import com.noah.smg.player.statistics.RewardsStats;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.player.statistics.TimeStats;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.TimeUtil;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public class RewardsInventory implements Listener {

    private PlayerData playerData;
    private StatisticsManager statisticsManager;
    private RewardsStats rewardsStats;
    private Inventory inventory;

    private int coins;
    private int exp;

    public RewardsInventory(Hub hub, PlayerData playerData, StatisticsManager statisticsManager) {
        this.playerData = playerData;
        this.statisticsManager = statisticsManager;
        this.rewardsStats = statisticsManager.getRewardStatistic(playerData);
        this.inventory = Bukkit.createInventory(null, 27, "Bubba The Slime");
        hub.registerEvents(this);

        long compute = this.rewardsStats.getNextDailyReward() - System.currentTimeMillis();
        int dailyRewardStreak = this.rewardsStats.getStreakDailyReward();
        int dailyRewardBonus = (dailyRewardStreak != 0 ? (dailyRewardStreak * 5) : 1);
        boolean dailyReward = this.rewardsStats.canGetDailyReward();

        double bonusPercent = (dailyRewardBonus / 100D);
        this.coins = 1000 + (int) (1000 * bonusPercent);
        this.exp = 10 + (int) (10 * bonusPercent);

        Material material = dailyReward ? Material.CHEST_MINECART : Material.MINECART;
        String streakBonus = (dailyRewardStreak != 0 ? "+" + dailyRewardBonus + "% (" + Lang.number(dailyRewardStreak, "day") + ")" : "None");
        String claimString = ChatColor.GRAY + (dailyReward ? "Click to claim!" : "You can claim this in " + ChatColor.WHITE + TimeUtil.format(compute) + ChatColor.WHITE + "!");

        ItemBuilder dailyRewardItem = new ItemBuilder(material)
                .name(ServerConstants.PRIMARY_COLOR + "Daily Reward")
                .lore(ChatColor.GRAY + "Claim this to get:",
                        ServerConstants.PRIMARY_COLOR + "   +1000 coins",
                        ServerConstants.PRIMARY_COLOR + "   +10 XP",
                        "",
                        ChatColor.GRAY + "Bonuses:",
                        "   " + ServerConstants.PRIMARY_COLOR + streakBonus,
                        "",
                        claimString);

        this.inventory.setItem(13, dailyRewardItem.build());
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

            if (itemName.equalsIgnoreCase("Daily Reward")) {
                if (!this.rewardsStats.canGetDailyReward()) {
                    playerData.sendMessage(Lang.wrong("Bubba", "Please wait till tomorrow to claim this!"));
                    return;
                }

                this.playerData.setCoins(this.playerData.getCoins() + this.coins);
                LevelData data = this.playerData.getLevels();
                data.setExp(data.getExp() + this.exp);

                this.rewardsStats.setNextDailyReward();
                this.statisticsManager.setRewardStatistics(playerData, this.rewardsStats);

                this.playerData.sendMessage(Lang.get("Bubba", "Claimed daily reward! You received %s and %s!", Lang.number(coins, "coin"), exp + " exp"));
                this.playerData.toBukkit().closeInventory();
            }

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


}
