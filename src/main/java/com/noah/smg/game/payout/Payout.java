package com.noah.smg.game.payout;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class Payout {

    final String BLANK = " ";
    private PlayerData player;
    private ArrayList<PayoutItem> items;

    public Payout(final PlayerData player) { //------------------------------
        this.items = new ArrayList<>();
        this.player = player;
    }

    public void add(final PayoutItem item) {
        this.items.add(item);
    }

    public void payout() {
        final Player bukkitPlayer = this.player.getPlayer();
        bukkitPlayer.sendMessage(Lang.DIVIDER);
        bukkitPlayer.sendMessage(ChatColor.WHITE + ChatColor.BOLD.toString() + "Payout");
        bukkitPlayer.sendMessage(" ");
        for (final PayoutItem item : this.items) {
            bukkitPlayer.sendMessage(item.message());
            switch (item.getType()) {
                case COIN: {
                    this.player.setCoins(this.player.getCoins() + item.getValue());
                    continue;
                }
                case CRATE: {
                    break;
                }
                case EXPERIENCE: {
                    LevelData levelManager = player.getLevels();
                    levelManager.setExp(levelManager.getExp() + item.getValue());
                    break;
                }
                default:
                    break;
            }
        }
        bukkitPlayer.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH.toString() + ChatColor.BOLD + "------");
        bukkitPlayer.sendMessage(PayoutType.COIN.getColor() + "+" + this.total(PayoutType.COIN) + " coins" + ChatColor.GRAY + " total");
        bukkitPlayer.sendMessage(PayoutType.EXPERIENCE.getColor() + "+" + this.total(PayoutType.EXPERIENCE) + " exp" + ChatColor.GRAY + " total");
        final int crates = this.total(PayoutType.CRATE);
        if (crates > 0) {
            bukkitPlayer.sendMessage(PayoutType.CRATE.getColor() + "+" + crates + " crates" + ChatColor.GRAY + " total");
        }
        bukkitPlayer.sendMessage(" ");
        bukkitPlayer.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.COIN.getColor() + this.player.getCoins() + " coins " + ChatColor.GRAY + ".");
        bukkitPlayer.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.EXPERIENCE.getColor() + this.player.getLevels().getExp() + " exp " + ChatColor.GRAY + ".");
        bukkitPlayer.sendMessage(" ");
        bukkitPlayer.sendMessage(Lang.DIVIDER);

        player.getLevels().levelUp();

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

    public ArrayList<PayoutItem> getItems() {
        return this.items;
    }
}
