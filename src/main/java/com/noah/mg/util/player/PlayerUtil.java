package com.noah.mg.util.player;

import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.stream.Collectors;

public class PlayerUtil {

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
