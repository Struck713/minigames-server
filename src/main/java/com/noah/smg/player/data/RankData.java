package com.noah.smg.player.data;

import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public enum RankData {

    MEMBER("Member", "", 0),
    BUILDER("Builder", ChatColor.AQUA + "Builder", 30),
    HELPER("Helper", ChatColor.DARK_AQUA + "Helper", 50),
    MOD("Mod", ChatColor.LIGHT_PURPLE + "Mod", 65),
    ADMIN("Admin", ChatColor.RED + "Admin", 80),
    CO_OWNER("Co-Owner", ChatColor.RED + "Co-Owner", 99),
    OWNER("Owner", ChatColor.RED + "Owner", 100);

    private String name;
    private String prefix;
    private int power;

    RankData(String name, String prefix, int power) {
        this.name = name;
        this.prefix = prefix;
        this.power = power;
    }

    public static RankData getByPower(final int power) {
        for (final RankData rank : values()) {
            if (rank.getPower() == power) {
                return rank;
            }
        }
        return RankData.MEMBER;
    }

    public static RankData getByName(final String name) {
        for (final RankData rank : values()) {
            if (rank.getName().equalsIgnoreCase(name)) {
                return rank;
            }
        }
        return null;
    }

    public static List<String> getRankNames() {
        return Arrays.stream(RankData.values()).map(RankData::getName).collect(Collectors.toList());
    }

    public static List<String> getPrefixes() {
        return Arrays.stream(RankData.values()).map(RankData::getPrefix).collect(Collectors.toList());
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

    public static void forEach(Consumer<RankData> dataConsumer) {
        for (RankData data : RankData.values()) dataConsumer.accept(data);
    }

}
