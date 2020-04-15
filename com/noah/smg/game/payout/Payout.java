package com.noah.smg.game.payout;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.LevelManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class Payout {
    final String DIVIDER;
    final String BLANK = " ";
    private ConnectedPlayer player;
    private ArrayList<PayoutItem> items;

    public Payout(final ConnectedPlayer player) { //------------------------------
        this.DIVIDER = ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + ChatColor.BOLD.toString() + "------------------------------";
        this.items = new ArrayList<>();
        this.player = player;
    }

    public void add(final PayoutItem item) {
        this.items.add(item);
    }

    public void payout() {
        final Player bukkitPlayer = this.player.getPlayer();
        bukkitPlayer.sendMessage(this.DIVIDER);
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
                    LevelManager levelManager = player.getLevelManager();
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
        bukkitPlayer.sendMessage(ChatColor.GRAY + "You now have " + PayoutType.EXPERIENCE.getColor() + this.player.getLevelManager().getExp() + " exp " + ChatColor.GRAY + ".");
        bukkitPlayer.sendMessage(" ");
        bukkitPlayer.sendMessage(this.DIVIDER);

        player.getLevelManager().levelUp();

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
