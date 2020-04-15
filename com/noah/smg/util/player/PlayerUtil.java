package com.noah.smg.util.player;

import com.noah.smg.util.ItemBuilder;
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

    public static void resetHealth(Player player) {
        player.setFoodLevel(20);
        player.setHealth(20.0);
    }

    public static void clear(Player player) {
        PlayerInventory playerInventory = player.getInventory();
        playerInventory.clear();
        playerInventory.setArmorContents(null);
    }


    public static void giveJoinItems(Player player) {
        PlayerInventory inventory = player.getInventory();
        inventory.setHeldItemSlot(4);
        ItemStack compass = new ItemBuilder(Material.COMPASS).name(ChatColor.YELLOW + "Game Selector").lore(ChatColor.GRAY + "Use this magical item to select games!").build();
        inventory.setItem(4, compass);
    }
    
    public static void setTablist(Player player) {
        String header = "\n" + ChatColor.YELLOW.toString() + ChatColor.BOLD + "Struck's Minigames\n";
        String footer = "\n" + ChatColor.GRAY + "Current games available:\n" + ChatColor.YELLOW + "TNTTag\n";
        setTablist(player, header, footer);
    }

    public static void setTablist(Player player, String headerString, String footerString) {
        PacketPlayOutPlayerListHeaderFooter packet = new PacketPlayOutPlayerListHeaderFooter();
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
