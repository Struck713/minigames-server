package com.noah.smg.util.item;

import com.noah.smg.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.Random;

public class ItemUtil {

    public static String getName(ItemStack clicked) {
        if (clicked == null || !clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return null;
        return ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
    }

    public static Material randomWoolColor() {
        Random random = new Random();
        switch (random.nextInt(11)) {
            case 0: return Material.RED_WOOL;
            case 1: return Material.ORANGE_WOOL;
            case 2: return Material.YELLOW_WOOL;
            case 3: return Material.LIME_WOOL;
            case 4: return Material.GREEN_WOOL;
            case 5: return Material.CYAN_WOOL;
            case 6: return Material.LIGHT_BLUE_WOOL;
            case 7: return Material.BLUE_WOOL;
            case 8: return Material.PURPLE_WOOL;
            case 9: return Material.MAGENTA_WOOL;
            case 10: return Material.PINK_WOOL;
            default: return Material.WHITE_WOOL;
        }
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
