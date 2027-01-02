package com.noah.mg.hub;

import com.noah.mg.ServerConstants;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemId;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/** The hotbar players have in the hub, which game lobbies add to. */
public class HubItems {

    private static final ItemStack GAME_SELECTOR = new ItemBuilder(Material.COMPASS)
            .name(ServerConstants.PRIMARY_COLOR + "Game Selector")
            .id(ItemId.HUB_GAME_SELECTOR)
            .lore(ChatColor.GRAY + "Use this magical item to select games!")
            .build();

    private static final ItemStack COSMETICS = new ItemBuilder(Material.CHEST)
            .name(ServerConstants.PRIMARY_COLOR + "Cosmetics")
            .id(ItemId.HUB_COSMETICS)
            .lore(ChatColor.GRAY + "Select your cosmetics here!")
            .build();

    private static final ItemStack FRIENDS = new ItemBuilder(Material.CAKE)
            .name(ServerConstants.PRIMARY_COLOR + "Friends")
            .id(ItemId.HUB_FRIENDS)
            .lore(ChatColor.GRAY + "Make new friends or connect with old ones.")
            .build();

    public static void give(Player player) {
        PlayerInventory inventory = player.getInventory();
        inventory.setHeldItemSlot(4);

        ItemStack profile = new ItemBuilder(Material.PLAYER_HEAD)
                .headOptions(player)
                .name(ServerConstants.PRIMARY_COLOR + "My Profile")
                .id(ItemId.HUB_PROFILE)
                .lore(ChatColor.GRAY + "View your statistics and more!")
                .build();

        inventory.setItem(3, COSMETICS);
        inventory.setItem(4, GAME_SELECTOR);
        inventory.setItem(5, FRIENDS);
        inventory.setItem(8, profile);
    }

}
