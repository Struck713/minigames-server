package com.noah.mg.player.data;

import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public enum Ranks {

    MEMBER("Member", "", 0),

//    BOUNCE("Bounce", ChatColor.GREEN + "Bounce", 10),
    REAL("Real", ChatColor.GOLD + "Real", 15),

    STREAMER("Streamer", ChatColor.DARK_PURPLE + "Streamer", 20),

    BUILDER("Builder", ChatColor.AQUA + "Builder", 30),
    HELPER("Helper", ChatColor.DARK_AQUA + "Helper", 50),
    MOD("Mod", ChatColor.LIGHT_PURPLE + "Mod", 65),
    ADMIN("Admin", ChatColor.RED + "Admin", 80),
    OWNER("Owner", ChatColor.RED + "Owner", 100),
    DEVELOPER("Developer", ChatColor.RED + "Dev", 101);

    private String name;
    private String prefix;
    private int power;

    Ranks(String name, String prefix, int power) {
        this.name = name;
        this.prefix = prefix;
        this.power = power;
    }

    public static Ranks getByPower(final int power) {
        for (final Ranks rank : values()) {
            if (rank.getPower() == power) {
                return rank;
            }
        }
        return Ranks.MEMBER;
    }

    public static Ranks getByName(final String name) {
        for (final Ranks rank : values()) {
            if (rank.getName().equalsIgnoreCase(name)) {
                return rank;
            }
        }
        return null;
    }

    public static List<String> getRankNames() {
        return Arrays.stream(Ranks.values()).map(Ranks::getName).collect(Collectors.toList());
    }

    public static List<String> getPrefixes() {
        return Arrays.stream(Ranks.values()).map(Ranks::getPrefix).collect(Collectors.toList());
    }

    public String getDisplayName(String name, ChatColor separator) {
        if (this == Ranks.MEMBER) return separator + name;
        return this.getPrefix() + separator.toString() + " " + name;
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

    public static double getMultiplier(Ranks rank) {
        switch (rank) {
            case DEVELOPER:
            case OWNER: return 2;
            case ADMIN:
            case MOD: return 1.5;
            case BUILDER:
            case HELPER: return 1.3;
//            case BOUNCE:
            case STREAMER:
            case REAL: return 1.5;
            default: return 0;
        }
    }

    public static void forEach(Consumer<Ranks> dataConsumer) {
        for (Ranks data : Ranks.values()) dataConsumer.accept(data);
    }

}
