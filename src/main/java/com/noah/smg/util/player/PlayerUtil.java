package com.noah.smg.util.player;

import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;
import java.util.stream.Collectors;

public class PlayerUtil {

    public static void reset(Player player) {
        player.setFoodLevel(20);
        player.setHealth(20.0);
        player.setGameMode(GameMode.SURVIVAL);
        PlayerUtil.clear(player);
    }

    public static void clear(Player player) {
        PlayerInventory playerInventory = player.getInventory();
        playerInventory.clear();
        playerInventory.setArmorContents(null);
    }


    public static void giveJoinItems(Player player) {
        PlayerInventory inventory = player.getInventory();
        inventory.setHeldItemSlot(4);
        ItemStack compass = new ItemBuilder(Material.COMPASS)
                .name(ServerConstants.PRIMARY_COLOR + "Game Selector")
                .lore(ChatColor.GRAY + "Use this magical item to select games!")
                .build();
        inventory.setItem(4, compass);
    }

    public static void broadcast(String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(message);
        }
    }

    public static List<String> getOnlinePlayersNames() {
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
    }


}
