package com.noah.mg.player.data;

import com.noah.mg.util.Lang;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;

@Getter
@Setter
public class LevelData {

    public static int getExp(int level) {
        return (int)((level + 300 * Math.pow(6, level / 30D)) / 4D) - 25;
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

    @Override
    public String toString() {
        return Lang.groupNumber(this.exp) + "/" + Lang.groupNumber(this.getExpNeeded());
    }

    public int getExpNeeded() {
        return LevelData.getExp(this.level);
    }

    public ChatColor getLevelColor() {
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