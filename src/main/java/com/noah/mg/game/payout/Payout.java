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

        // make multipliers
        List<PayoutItem> multipliers = new ArrayList<>();
        this.items.removeIf(payoutItem -> {
            if (!(payoutItem instanceof PayoutMultiplier)) return false;
            PayoutMultiplier multiplier = (PayoutMultiplier) payoutItem;
            multipliers.add(multiplier.construct(this.total(multiplier.getType())));
            return true;
        });
        this.items.addAll(multipliers);

        if (RandomUtil.random(0, 100) <= 5) this.items.add(new PayoutItem(PayoutType.CRATE, 1, "Participation"));

        this.items.sort(Comparator.comparingInt(o -> o.getType().ordinal()));
        this.items.forEach(item -> {
            this.player.sendMessage(item.message());
            // Experience is added after the summary, so that a level up is announced below it.
            if (item.getType() != PayoutType.EXPERIENCE) item.execute(this.player);
        });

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
        this.player.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.COIN.getColor() + this.player.getCoins() + " coins" + ChatColor.GRAY + ".");
        this.player.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.EXPERIENCE.getColor() + (this.player.getLevels().getExp() + totalExp) + " exp" + ChatColor.GRAY + ".");
        this.player.sendMessage(" ");
        this.player.sendMessage(Lang.DIVIDER);
        PayoutType.EXPERIENCE.execute(this.player, totalExp);

        this.items = null;
    }

    public int total(final PayoutType type) {
        int ret = 0;
        for (final PayoutItem item : this.items) {
            if (item.getType() == type) {
                ret += item.getValue();
            }
        }
        return ret;
    }

}
