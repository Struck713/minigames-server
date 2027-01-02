package com.noah.mg.game.payout;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.player.PlayerUtil;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Payout {

    public static void dontPayout(SlimePlayer player) {
        player.sendMessage(Lang.DIVIDER);
        player.sendMessage(ChatColor.WHITE + ChatColor.BOLD.toString() + "Payout");
        player.sendMessage(" ");
        player.sendMessage(ChatColor.WHITE + "You must participate in the game to earn rewards!");
        player.sendMessage(ChatColor.WHITE + "Stay in this game lobby to participate next time.");
        player.sendMessage(" ");
        player.sendMessage(Lang.DIVIDER);
    }

    private SlimePlayer player;
    private List<PayoutItem> items;
    private boolean soloMode;

    public Payout(SlimePlayer player, boolean soloMode) {
        this.player = player;
        this.items = new ArrayList<>();
        this.soloMode = soloMode;
    }

    public void add(PayoutItem item) {
        this.items.add(item);
    }

    public void payout() {
        PlayerUtil.clearChat(this.player.toBukkit());

        this.player.sendMessage(Lang.DIVIDER);
        this.player.sendMessage(ChatColor.WHITE + ChatColor.BOLD.toString() + "Payout");
        this.player.sendMessage(" ");

        if (this.soloMode) {
            this.player.sendMessage(ChatColor.WHITE + "You are playing in " + ServerConstants.PRIMARY_COLOR + "Solo Mode" + ChatColor.WHITE + ".");
            this.player.sendMessage(ChatColor.WHITE + "Play in " + ServerConstants.PRIMARY_COLOR + "Competitive Mode" + ChatColor.WHITE + " to earn more rewards!");
            this.player.sendMessage(" ");
        }

        this.items = applyBonuses(this.items);

        if (RandomUtil.random(0, 100) <= 5) this.items.add(new PayoutItem(PayoutType.CRATE, 1, "Participation"));

        this.items.sort(Comparator.comparingInt(o -> o.getType().ordinal()));
        this.items.forEach(item -> this.player.sendMessage(item.message()));

        this.player.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + ChatColor.BOLD + "------");

        int totalCoins = this.total(PayoutType.COIN);
        this.player.sendMessage(PayoutType.COIN.getText(totalCoins) + ChatColor.GRAY + " total");

        int totalExp = this.total(PayoutType.EXPERIENCE);
        this.player.sendMessage(PayoutType.EXPERIENCE.getText(totalExp) + ChatColor.GRAY + " total");

        int crates = this.total(PayoutType.CRATE);
        if (crates > 0) {
            this.player.sendMessage(" ");
            this.player.sendMessage(ChatColor.GRAY + "You found " + PayoutType.CRATE.getText(crates) + ChatColor.GRAY + "!");
        }

        this.player.sendMessage(" ");
        this.player.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.COIN.getColor() + (this.player.getCoins() + totalCoins) + " coins" + ChatColor.GRAY + ".");
        this.player.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.EXPERIENCE.getColor() + (this.player.getLevels().getExp() + totalExp) + " exp" + ChatColor.GRAY + ".");
        this.player.sendMessage(" ");
        this.player.sendMessage(Lang.DIVIDER);

        // Paid after the summary, so that a level up is announced below it.
        for (PayoutType type : PayoutType.values()) type.execute(this.player, this.total(type));

        this.items = null;
    }

    public int total(final PayoutType type) {
        return total(this.items, type);
    }

    /**
     * Replaces each bonus with the item it is worth, listed after the base items. Every bonus is
     * worked out from the base items alone, so bonuses do not compound.
     */
    static List<PayoutItem> applyBonuses(List<PayoutItem> items) {
        List<PayoutItem> baseItems = items.stream().filter(item -> !(item instanceof PayoutBonus)).toList();

        List<PayoutItem> paidItems = new ArrayList<>(baseItems);
        for (PayoutItem item : items) {
            if (item instanceof PayoutBonus bonus) paidItems.add(bonus.construct(total(baseItems, bonus.getType())));
        }
        return paidItems;
    }

    static int total(List<PayoutItem> items, PayoutType type) {
        return items.stream().filter(item -> item.getType() == type).mapToInt(PayoutItem::getValue).sum();
    }

}
