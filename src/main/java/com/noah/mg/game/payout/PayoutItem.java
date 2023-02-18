package com.noah.mg.game.payout;

import com.noah.mg.player.data.LevelData;
import com.noah.mg.player.data.PlayerData;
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

    public void execute(PlayerData player) {
        this.type.execute(player, this.value);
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

    public String getReason() {
        return this.reason;
    }

}
