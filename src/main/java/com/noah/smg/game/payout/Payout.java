package com.noah.smg.game.payout;

import com.noah.smg.ServerConstants;
import com.noah.smg.game.Game;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Payout {

    private PlayerData player;
    private List<PayoutItem> items;

    public Payout(PlayerData player) {
        this.player = player;
        this.items = new ArrayList<>();
    }

    public void add(PayoutItem item) {
        this.items.add(item);
    }

    public void payout(boolean competitive) {
        PlayerUtil.clearChat(player.toBukkit());

        player.sendMessage(Lang.DIVIDER);
        player.sendMessage(ChatColor.WHITE + ChatColor.BOLD.toString() + "Payout");
        player.sendMessage(" ");

        if (!competitive) {
            player.sendMessage(ChatColor.WHITE + "You are playing in " + ServerConstants.PRIMARY_COLOR + "Solo Mode" + ChatColor.WHITE + ".");
            player.sendMessage(ChatColor.WHITE + "Play in " + ServerConstants.PRIMARY_COLOR + "Competitive Mode" + ChatColor.WHITE + " to earn more rewards!");
            player.sendMessage(" ");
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

        this.items.sort(Comparator.comparingInt(o -> o.getType().ordinal()));
        this.items.forEach(item -> {
            player.sendMessage(item.message());
            switch (item.getType()) {
                case COIN: this.player.setCoins(this.player.getCoins() + item.getValue()); return;
                case EXPERIENCE:
                    LevelData levelManager = this.player.getLevels();
                    levelManager.setExp(levelManager.getExp() + item.getValue());
                    return;
                case CRATE:
                default:
            }
        });

        player.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + ChatColor.BOLD + "------");

        int totalCoins = this.total(PayoutType.COIN);
        player.sendMessage(PayoutType.COIN.getText(totalCoins) + ChatColor.GRAY + " total");

        int totalExp = this.total(PayoutType.EXPERIENCE);
        player.sendMessage(PayoutType.EXPERIENCE.getText(totalExp) + ChatColor.GRAY + " total");

        int crates = this.total(PayoutType.CRATE);
        if (crates > 0) player.sendMessage(PayoutType.CRATE.getText(crates) + ChatColor.GRAY + " total");

        player.sendMessage(" ");
        player.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.COIN.getColor() + this.player.getCoins() + " coins" + ChatColor.GRAY + ".");
        player.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.EXPERIENCE.getColor() + this.player.getLevels().getExp() + " exp" + ChatColor.GRAY + ".");
        player.sendMessage(" ");
        player.sendMessage(Lang.DIVIDER);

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

    public List<PayoutItem> getItems() {
        return this.items;
    }
}
