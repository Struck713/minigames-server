package com.noah.smg.player.data;

import com.noah.smg.util.Lang;
import com.noah.smg.util.player.SoundUtil;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
public class LevelData {

    public static double getExp(int level) {
        return ((level + 300.0D * Math.pow(6.0D, level / 30)) / 4.0D) - 25.0D;
    }

    public static int getTotalExp(int level) {
        int total = 0;
        for (int i = 0; i<level; i++) {
            total += getExp(i);
        }
        return total;
    }

    private int exp;
    private int level;

    public LevelData(int level, int exp) {
        this.level = level;
        this.exp = exp;
    }

    public ChatColor getLevelColor() {
        if (level > 20 && level <= 40) {
            return ChatColor.GOLD;
        }
        if (level > 40 && level <= 60) {
            return ChatColor.LIGHT_PURPLE;
        }
        if (level > 60 && level <= 80) {
            return ChatColor.AQUA;
        }
        if (level > 80 && level <= 100) {
            return ChatColor.DARK_AQUA;
        }
        if (level > 100) {
            return ChatColor.DARK_RED;
        }
        return ChatColor.YELLOW;
    }

}