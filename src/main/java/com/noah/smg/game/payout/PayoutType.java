package com.noah.smg.game.payout;

import org.bukkit.ChatColor;

public enum PayoutType {
    COIN(ChatColor.YELLOW),
    CRATE(ChatColor.GOLD),
    EXPERIENCE(ChatColor.GREEN);

    private ChatColor color;

    private PayoutType(final ChatColor color) {
        this.color = color;
    }

    public ChatColor getColor() {
        return this.color;
    }
}
