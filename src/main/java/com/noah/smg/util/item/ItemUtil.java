package com.noah.smg.util.item;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemUtil {

    public static String getName(ItemStack clicked) {
        ItemMeta itemMeta = clicked.getItemMeta();
        if (clicked == null || !clicked.hasItemMeta() || !itemMeta.hasDisplayName()) return null;
        return ChatColor.stripColor(itemMeta.getDisplayName());
    }

}
