package com.noah.smg.util.item;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;

public class ItemUtil {

    public static String getName(ItemStack clicked) {
        if (clicked == null || !clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return null;
        return ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
    }

}
