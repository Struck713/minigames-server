package com.noah.mg.player;

import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum SlimeRank {

    MEMBER("Member", "", '\0', 0),

//    BOUNCE("Bounce", ChatColor.GREEN + "Bounce", 10),
    REAL("Real", ChatColor.GOLD + "Real", '\uE000', 15),

    STREAMER("Streamer", ChatColor.DARK_PURPLE + "Streamer", '\uE001', 20),

    BUILDER("Builder", ChatColor.AQUA + "Builder", '\uE002', 30),
    HELPER("Helper", ChatColor.DARK_AQUA + "Helper", '\uE003', 50),
    MOD("Mod", ChatColor.LIGHT_PURPLE + "Mod", '\uE004', 65),
    ADMIN("Admin", ChatColor.RED + "Admin", '\uE005', 80),
    OWNER("Owner", ChatColor.RED + "Owner", '\uE006', 100),
    DEVELOPER("Developer", ChatColor.RED + "Dev", '\uE007', 101);

    private String name;
    private String prefix;
    private char unicode;
    private int power;

    SlimeRank(String name, String prefix, char unicode, int power) {
        this.name = name;
        this.prefix = prefix;
        this.unicode = unicode;
        this.power = power;
    }

    public static SlimeRank getByPower(final int power) {
        for (final SlimeRank rank : values()) {
            if (rank.getPower() == power) {
                return rank;
            }
        }
        return SlimeRank.MEMBER;
    }

    public static SlimeRank getByName(final String name) {
        for (final SlimeRank rank : values()) {
            if (rank.getName().equalsIgnoreCase(name)) {
                return rank;
            }
        }
        return null;
    }

    public static List<String> getRankNames() {
        return Arrays.stream(SlimeRank.values()).map(SlimeRank::getName).collect(Collectors.toList());
    }

    public static List<String> getPrefixes() {
        return Arrays.stream(SlimeRank.values()).map(SlimeRank::getPrefix).collect(Collectors.toList());
    }

    public String getDisplayName(String name, ChatColor separator) {
        if (this == SlimeRank.MEMBER) return separator + name;
        return this.getPrefix() + separator.toString() + " " + name;
    }

    public String getName() {
        return this.name;
    }

    public String getPrefix() {
        return this.getPrefix(false);
    }
    public String getPrefix(boolean traditional) { return traditional ? ChatColor.WHITE + this.prefix : ChatColor.WHITE.toString() + this.unicode; }

    public int getPower() {
        return this.power;
    }

    public static double getMultiplier(SlimeRank rank) {
        return switch (rank) {
            case DEVELOPER, OWNER -> 2;
            case ADMIN, MOD -> 0.5;
            case BUILDER, HELPER -> 0.4;
//            case BOUNCE:
            case STREAMER, REAL -> 0.3;
            default -> 0;
        };
    }

    public static void forEach(Consumer<SlimeRank> dataConsumer) {
        for (SlimeRank data : SlimeRank.values()) dataConsumer.accept(data);
    }

}
