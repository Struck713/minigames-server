package com.noah.smg.util;

import org.bukkit.ChatColor;
import org.bukkit.Location;

public class Lang {

    public static final String DIVIDER = ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + ChatColor.BOLD + "------------------------------";

    // —
    public static String get(final String module, final String message) {
        return ChatColor.GREEN + module + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + message;
    }

    public static String important(String module, String message) {
        return ChatColor.RED + module + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + message;
    }

    public static String regMenu(final String module, final String info, final String... list) {
        final StringBuilder sb = new StringBuilder();
        sb.append(ChatColor.GREEN + module + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + info + "\n");
        for (final String item : list) {
            sb.append(ChatColor.GRAY + " - " + item + "\n");
        }
        return sb.toString();
    }

    public static String helpMenu(final String module, final String... list) {
        return regMenu(module, "Listing help:", list);
    }

    public static String location(Location location) {
        return location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ();
    }

    public static String capitalizeFirst(String string) {
        string = string.toLowerCase();
        return Character.toUpperCase(string.charAt(0)) + string.substring(1);
    }

}
