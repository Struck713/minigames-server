package com.noah.smg.game.payout;

import org.bukkit.ChatColor;

public class PayoutItem {
    private PayoutType type;
    private int value;
    private String reason;

    public PayoutItem(final PayoutType type, final int value, final String reason) {
        this.type = type;
        this.value = value;
        this.reason = reason;
    }

    public PayoutItem(final PayoutType type, final int value) {
        this(type, value, null);
    }

    public String message() {
        final ChatColor color = this.type.getColor();
        final String base = color + "+" + this.value;
        if (this.reason == null) {
            return base;
        }
        return base + ChatColor.GRAY + " for " + ChatColor.WHITE + this.reason;
    }

    public PayoutType getType() {
        return this.type;
    }

    public int getValue() {
        return this.value;
    }
}
