package com.noah.smg.util.item;

import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.Arrays;

public class ItemUtil {

    public static String getName(ItemStack clicked) {
        if (clicked == null || !clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return null;
        return ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
    }

    public static ItemStack createBook(String displayName, String name, String... pages) {
        ItemStack stack = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) stack.getItemMeta();
        meta.setDisplayName(displayName);
        meta.setTitle(name);
        meta.setPages(pages);
        meta.setAuthor(ServerConstants.SERVER_NAME);
        stack.setItemMeta(meta);
        return stack;
    }

}
