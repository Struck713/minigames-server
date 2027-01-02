package com.noah.mg.util.item;

import java.util.UUID;

import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;


public class ItemUtil {

    public static String getName(ItemStack clicked) {
        if (clicked == null || !clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return null;
        return ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
    }

    private static final NamespacedKey ID_KEY = NamespacedKey.fromString("minigames:item_id");

    public static void setId(ItemMeta meta, ItemId id) {
        meta.getPersistentDataContainer().set(ID_KEY, PersistentDataType.STRING, id.name());
    }

    /** @return null if the item is not one the plugin tagged */
    public static ItemId readId(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta()) return null;
        return ItemId.fromStored(itemStack.getItemMeta().getPersistentDataContainer().get(ID_KEY, PersistentDataType.STRING));
    }

    public static void drop(Location location, ItemStack itemStack) {
        Item item = location.getWorld().dropItem(location, itemStack);
        if (itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName()) {
            item.setCustomName(itemStack.getItemMeta().getDisplayName());
            item.setCustomNameVisible(true);
        }
    }

    public static Pair<String, ItemStack> addUnique(JavaPlugin plugin, ItemStack itemStack) {
        ItemMeta meta = itemStack.getItemMeta();
        String randomId = UUID.randomUUID().toString();
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "unique"), PersistentDataType.STRING, randomId);
        itemStack.setItemMeta(meta);
        return Pair.of(randomId, itemStack);
    }

    public static String readUnique(JavaPlugin plugin, ItemStack itemStack) {
        ItemMeta meta = itemStack.getItemMeta();
        NamespacedKey key = new NamespacedKey(plugin, "unique");
        PersistentDataContainer container = meta.getPersistentDataContainer();
        if (!container.has(key, PersistentDataType.STRING)) return null;
        return container.get(key, PersistentDataType.STRING);
    }

}
