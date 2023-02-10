package com.noah.smg.game.payout;

import com.noah.smg.game.Game;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class Payout {

    private Game game;
    private PlayerData player;
    private List<PayoutItem> items;

    public Payout(Game game, PlayerData player) {
        this.game = game;
        this.player = player;
        this.items = new ArrayList<>();
    }

    public void add(PayoutItem item) {
        this.items.add(item);
    }

    public void payout() {
        Player bukkitPlayer = this.player.toBukkit();
        PlayerUtil.clearChat(bukkitPlayer);

        bukkitPlayer.sendMessage(Lang.DIVIDER);
        bukkitPlayer.sendMessage(ChatColor.WHITE + ChatColor.BOLD.toString() + "Payout");
        bukkitPlayer.sendMessage(" ");

        if (this.game.isBoosted()) {
            this.add(new PayoutItem(PayoutType.COIN, this.total(PayoutType.COIN) * 2, ChatColor.GOLD.toString() + ChatColor.BOLD + "⭐ DOUBLE COINS"));
        }

        for (PayoutItem item : this.items) {
            bukkitPlayer.sendMessage(item.message());
            switch (item.getType()) {
                case COIN: this.player.setCoins(this.player.getCoins() + item.getValue()); continue;
                case EXPERIENCE:
                    LevelData levelManager = this.player.getLevels();
                    levelManager.setExp(levelManager.getExp() + item.getValue());
                    break;
                case CRATE:
                default: break;
            }
        }

        bukkitPlayer.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + ChatColor.BOLD + "------");

        int totalCoins = this.total(PayoutType.COIN);
        bukkitPlayer.sendMessage(PayoutType.COIN.getText(totalCoins) + ChatColor.GRAY + " total");

        int totalExp = this.total(PayoutType.EXPERIENCE);
        bukkitPlayer.sendMessage(PayoutType.EXPERIENCE.getText(totalExp) + ChatColor.GRAY + " total");

        int crates = this.total(PayoutType.CRATE);
        if (crates > 0) bukkitPlayer.sendMessage(PayoutType.CRATE.getText(crates) + ChatColor.GRAY + " total");

        bukkitPlayer.sendMessage(" ");
        bukkitPlayer.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.COIN.getColor() + this.player.getCoins() + " coins" + ChatColor.GRAY + ".");
        bukkitPlayer.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.EXPERIENCE.getColor() + this.player.getLevels().getExp() + " exp" + ChatColor.GRAY + ".");
        bukkitPlayer.sendMessage(" ");
        bukkitPlayer.sendMessage(Lang.DIVIDER);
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
