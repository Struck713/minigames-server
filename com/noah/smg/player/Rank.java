package com.noah.smg.player;

import org.bukkit.ChatColor;

public enum Rank {

    MEMBER("Member", "", 0),
    HELPER("Helper", ChatColor.DARK_AQUA + "Helper", 50),
    MOD("Mod", ChatColor.LIGHT_PURPLE + "Mod", 65),
    ADMIN("Admin", ChatColor.RED + "Admin", 80),
    CO_OWNER("Co-Owner", ChatColor.RED + "Co-Owner", 99),
    OWNER("Owner", ChatColor.RED + "Owner", 100);

    private String name;
    private String prefix;
    private int power;

    private Rank(String name, String prefix, int power) {
        this.name = name;
        this.prefix = prefix;
        this.power = power;
    }

    public static Rank getByPower(final int power) {
        for (final Rank rank : values()) {
            if (rank.getPower() == power) {
                return rank;
            }
        }
        return Rank.MEMBER;
    }

    public static Rank getByName(final String name) {
        for (final Rank rank : values()) {
            if (rank.getName().equalsIgnoreCase(name)) {
                return rank;
            }
        }
        return null;
    }

    public String getName() {
        return this.name;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public int getPower() {
        return this.power;
    }
}
