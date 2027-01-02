package com.noah.mg.util.player;

import com.noah.mg.ServerConstants;
import com.noah.mg.util.item.ItemId;
import com.noah.mg.util.item.ItemBuilder;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.stream.Collectors;

public class PlayerUtil {

    private static ItemStack GAME_SELECTOR = new ItemBuilder(Material.COMPASS)
            .name(ServerConstants.PRIMARY_COLOR + "Game Selector")
            .id(ItemId.HUB_GAME_SELECTOR)
            .lore(ChatColor.GRAY + "Use this magical item to select games!")
            .build();

    private static ItemStack COSMETICS = new ItemBuilder(Material.CHEST)
            .name(ServerConstants.PRIMARY_COLOR + "Cosmetics")
            .id(ItemId.HUB_COSMETICS)
            .lore(ChatColor.GRAY + "Select your cosmetics here!")
            .build();

    private static ItemStack FRIENDS = new ItemBuilder(Material.CAKE)
            .name(ServerConstants.PRIMARY_COLOR + "Friends")
            .id(ItemId.HUB_FRIENDS)
            .lore(ChatColor.GRAY + "Make new friends or connect with old ones.")
            .build();

    public static void reset(Player player) {
        player.setFoodLevel(20);
        player.setHealth(20.0);
        player.setGameMode(GameMode.SURVIVAL);
        player.getAttribute(Attribute.SCALE).setBaseValue(1.0);
        for (PotionEffect potionEffect : player.getActivePotionEffects()) player.removePotionEffect(potionEffect.getType());
        PlayerUtil.clear(player);
    }

    public static void clear(Player player) {
        PlayerInventory playerInventory = player.getInventory();
        playerInventory.clear();
        playerInventory.setArmorContents(null);
    }

    public static void clearChat(Player player) {
        player.sendMessage(StringUtils.repeat("\n ", 10));
    }

    public static void giveJoinItems(Player player) {
        PlayerInventory inventory = player.getInventory();
        inventory.setHeldItemSlot(4);

        ItemStack profile = new ItemBuilder(Material.PLAYER_HEAD)
                .headOptions(player)
                .name(ServerConstants.PRIMARY_COLOR + "My Profile")
                .id(ItemId.HUB_PROFILE)
                .lore(ChatColor.GRAY + "View your statistics and more!")
                .build();

        inventory.setItem(3, PlayerUtil.COSMETICS);
        inventory.setItem(4, PlayerUtil.GAME_SELECTOR);
        inventory.setItem(5, PlayerUtil.FRIENDS);
        inventory.setItem(8, profile);
    }

    public static void broadcast(String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(message);
        }
    }

    public static List<String> getOnlinePlayersNames() {
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .collect(Collectors.toList());
    }

}
