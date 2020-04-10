package com.noah.smg.util;

import net.minecraft.server.v1_13_R2.IChatBaseComponent;
import net.minecraft.server.v1_13_R2.Packet;
import net.minecraft.server.v1_13_R2.PacketPlayOutPlayerListHeaderFooter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_13_R2.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class PlayerUtil {

    public static void resetHealth(final Player player) {
        player.setFoodLevel(20);
        player.setHealth(20.0);
    }

    public static void giveJoinItems(final Player player) {
        final PlayerInventory inventory = player.getInventory();
        inventory.setHeldItemSlot(4);
        final ItemStack compass = new ItemBuilder(Material.COMPASS).name(ChatColor.YELLOW + "Game Selector").lore(ChatColor.GRAY + "Use this magical item to select games!").build();
        inventory.setItem(4, compass);
    }

    public static void setTablist(final Player player) {
        final String header = "\n" + ChatColor.YELLOW.toString() + ChatColor.BOLD + "Struck's Minigames\n";
        final String footer = "\n" + ChatColor.GRAY + "Current games available:\n" + ChatColor.YELLOW + "TNTTag\n";
        setTablist(player, header, footer);
    }

    public static void setTablist(final Player player, final String headerString, final String footerString) {
        final PacketPlayOutPlayerListHeaderFooter packet = new PacketPlayOutPlayerListHeaderFooter();
        packet.header = IChatBaseComponent.ChatSerializer.a("{\"text\":\"" + headerString + "\"}");
        packet.footer = IChatBaseComponent.ChatSerializer.a("{\"text\":\"" + footerString + "\"}");
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket((Packet) packet);
    }

    public static void broadcast(String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(message);
        }
    }


}
