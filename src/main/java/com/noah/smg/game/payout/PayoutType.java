package com.noah.smg.game.payout;

import org.bukkit.ChatColor;

public enum PayoutType {

    COIN("coin", "coins", ChatColor.YELLOW),
    CRATE("crate", "crates", ChatColor.GOLD),
    EXPERIENCE("exp", "exp", ChatColor.GREEN);

    private String name;
    private String namePlural;
    private ChatColor color;

    PayoutType(String name, String namePlural, ChatColor color) {
        this.name = name;
        this.namePlural = namePlural;
        this.color = color;
    }

    public String getText(int value) {
        return this.color.toString() + "+" + value + " " + ((value == 1) ? this.name : this.namePlural);
    }

    public ChatColor getColor() {
        return this.color;
    }
}
