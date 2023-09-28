package com.noah.mg.util;

import com.noah.mg.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.Location;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;

public class Lang {

    public static final NumberFormat NUMBER_FORMAT_GROUPED = NumberFormat.getInstance();
    public static final NumberFormat NUMBER_FORMAT = new DecimalFormat("#.##");
    public static final String DIVIDER = ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + ChatColor.BOLD + "------------------------------" + ChatColor.RESET;
    public static final String SPACER = ChatColor.DARK_GRAY + " - ";
    public static final String DOUBLE_COINS = ChatColor.GOLD.toString() + ChatColor.BOLD + "⛃ DOUBLE COINS";
    //public static final String DOUBLE_COINS = ChatColor.GOLD.toString() + ChatColor.BOLD + ChatColor.MAGIC + "D" + ChatColor.RESET + ChatColor.GOLD + ChatColor.BOLD + "> DOUBLE COINS <" + ChatColor.GOLD + ChatColor.BOLD + ChatColor.MAGIC + "C";

    // —
    public static String get(String module, String message, String... args) {
        message = Lang.format(message, args, ChatColor.WHITE, ChatColor.GRAY);
        return ServerConstants.PRIMARY_COLOR + module + Lang.SPACER + message;
    }

    public static String wrong(String module, String message, String... args) {
        message = Lang.format(message, args, ChatColor.WHITE, ChatColor.RED);
        return ServerConstants.PRIMARY_COLOR + module + Lang.SPACER + message;
    }

    public static String important(String module, String message, String... args) {
        message = Lang.format(message, args, ChatColor.WHITE, ChatColor.GRAY);
        return ChatColor.RED + module + Lang.SPACER + message;
    }

    public static String regMenu(final String module, final String info, final String... list) {
        return regMenu(module, info, Arrays.asList(list));
    }

    public static String regMenu(String module, String info, List<String> list) {
        final StringBuilder sb = new StringBuilder();
        sb.append(ServerConstants.PRIMARY_COLOR + module + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + info + "\n");
        for (final String item : list) {
            sb.append(ChatColor.GRAY + " - " + item + "\n");
        }
        return sb.toString();
    }

    public static String helpMenu(String module, String... list) {
        return helpMenu(module, Arrays.asList(list));
    }

    public static String helpMenu(String module, List<String> list) {
        return regMenu(module, "Listing help:", list);
    }

    public static String location(Location location) {
        return location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ();
    }

    public static String format(String message, String[] args, ChatColor highlight, ChatColor textColor) {
        return Lang.format(message, Arrays.asList(args), highlight, textColor);
    }

    public static String format(String message, List<String> args, ChatColor highlight, ChatColor textColor) {
        message = textColor + message;
        if (args.size() == 0) return message;
        return String.format(
                message,
                args.stream()
                        .map(string -> highlight + string + textColor)
                        .toArray(String[]::new)
        );
    }

    public static <T extends Object> String list(List<T> objects) {
        if (objects == null || objects.isEmpty()) return ChatColor.WHITE + "None";
        StringBuilder sb = new StringBuilder();
        objects.forEach(x -> sb.append(ChatColor.GRAY + " - " + ChatColor.WHITE + x + "\n"));
        return "\n" + sb.substring(0, sb.length() - 1);
    }

    public static String separate(String string, int limit, String separator) {
        StringBuilder builder = new StringBuilder();
        int charactersLeft = string.length();

        int lastIndex = 0;
        int nextSpace = string.indexOf(' ', limit);
        for (; charactersLeft > 0; charactersLeft -= limit) {
            if (lastIndex >= string.length()) break;
            String line = string.substring(lastIndex, (nextSpace == -1) ? string.length() : nextSpace);
            builder.append(line + separator);
            lastIndex += line.length() + 1;
            nextSpace = string.indexOf(' ', lastIndex + limit);
        }

        return builder.substring(0, builder.length() - separator.length());
    }

    public static String capitalizeFirst(String string) {
        string = string.toLowerCase();
        return Character.toUpperCase(string.charAt(0)) + string.substring(1);
    }

    public static String number(long value, String singular) {
        return Lang.number(value, singular, singular + "s");
    }

    public static String number(long value, String singular, String plural) {
        String formatted = Lang.groupNumber(value) + " ";
        if (value == 1) return formatted + singular;
        return formatted + plural;
    }

    public static String groupNumber(long value) {
        if (!NUMBER_FORMAT_GROUPED.isGroupingUsed()) NUMBER_FORMAT_GROUPED.setGroupingUsed(true);
        return NUMBER_FORMAT_GROUPED.format(value);
    }

}
