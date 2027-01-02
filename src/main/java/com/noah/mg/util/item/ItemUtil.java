package com.noah.mg.util.item;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.profile.PlayerProfile;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.SlimeLevel;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;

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
        // the only book the plugin hands out is the lobby's How To Play
        setId(meta, ItemId.LOBBY_HOW_TO_PLAY);
        stack.setItemMeta(meta);
        return stack;
    }

    public static ItemStack createHead(SlimePlayer player, PlayerProfile profile, StatisticsManager.TimeStatistics timeStats) {
        Game game = player.getGame();
        SlimeLevel levels = player.getLevels();

        boolean online = player.isOnline();
        long lastOnline = timeStats.getLast();
        String gameLocation = ChatColor.BLUE + (game == null ? "In Hub" : "Playing " + game.getName()) + ChatColor.GRAY + ChatColor.ITALIC + " (Click to teleport)";
        String displayName = player.getRank().getDisplayName(profile.getName(), ChatColor.WHITE);
        String playTime = "   " + ChatColor.GRAY + TimeUtil.format(online ? timeStats.getCurrentOnline() : timeStats.getOnline(), ", \n   " + ChatColor.GRAY);
        String status = online ? ChatColor.GREEN + "NOW" : ChatColor.GRAY + TimeUtil.DEFAULT_FORMAT_12.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(lastOnline), ServerConstants.TIME_ZONE));

        return new ItemBuilder(Material.PLAYER_HEAD)
                .headOptions(profile)
                .name(displayName)
                .lore(
                        online ? gameLocation : ChatColor.RED + "Offline",
                        " ",
                        ChatColor.WHITE + "Coins: " + ServerConstants.PRIMARY_COLOR + Lang.groupNumber(player.getCoins()),
                        ChatColor.WHITE + "Level: " + ServerConstants.PRIMARY_COLOR + Lang.groupNumber(levels.getLevel()),
                        ChatColor.WHITE + "Experience: " + ServerConstants.PRIMARY_COLOR + levels,
                        " ",
                        ChatColor.WHITE + "Last Online: " + status,
                        ChatColor.WHITE + "Time Played:",
                        ChatColor.GRAY + playTime
                ).build();
    }

}
