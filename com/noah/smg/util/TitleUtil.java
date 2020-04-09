package com.noah.smg.util;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

public class TitleUtil {
    public static void sendTitle(final Player p, final String title, final String subtitle, final int fadeIn, final int stay, final int fadeOut) {
        p.sendTitle(title, subtitle, fadeIn * 20, stay * 20, fadeOut * 20);
    }

    public static void sendActionBar(final Player p, final String msg) {
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(msg));
    }
}
