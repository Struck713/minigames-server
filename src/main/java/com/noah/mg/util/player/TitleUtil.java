package com.noah.mg.util.player;

import com.noah.mg.player.data.PlayerData;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

public class TitleUtil {
    
    public static void sendTitle(Player player, String title, String subtitle) {
        sendTitle(player, title, subtitle, 1, 3, 1);
    }
    
    public static void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        player.sendTitle(title, subtitle, fadeIn * 20, stay * 20, fadeOut * 20);
    }

    public static void sendActionBar(Player player, String msg) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(msg));
    }

    public static void sendTitle(PlayerData player, String title, String subtitle) {
        sendTitle(player, title, subtitle, 1, 3, 1);
    }

    public static void sendTitle(PlayerData player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        sendTitle(player.toBukkit(), title, subtitle, fadeIn, stay, fadeOut);
    }

    public static void sendActionBar(PlayerData player, String msg) {
        sendActionBar(player.toBukkit(), msg);
    }

}
