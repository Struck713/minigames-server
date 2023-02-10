package com.noah.smg.game.payout;

import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;

public class PayoutItem {

    private PayoutType type;
    private int value;
    private String reason;

    public PayoutItem(PayoutType type, int value, String reason) {
        this.type = type;
        this.value = value;
        this.reason = reason;
    }

    public PayoutItem(PayoutType type, int value) {
        this(type, value, null);
    }

    public String message() {
        if (this.reason == null) return this.type.getText(this.value);
        return this.type.getText(this.value) + ChatColor.GRAY + " for " + ChatColor.WHITE + this.reason;
    }

    public PayoutType getType() {
        return this.type;
    }

    public int getValue() {
        return this.value;
    }
}
