package com.noah.mg.player;

import com.noah.mg.util.Lang;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;

@Getter
@Setter
public class SlimeLevel {

    public static final int MAXIMUM_LEVEL = 100;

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

    private volatile int exp;
    private volatile int level;

    public SlimeLevel(int level, int exp) {
        this.level = level;
        this.exp = exp;
    }

    @Override
    public String toString() {
        return Lang.groupNumber(this.exp) + "/" + Lang.groupNumber(this.getExpNeeded());
    }

    public int getExpNeeded() {
        return SlimeLevel.getExp(this.level);
    }

    /**
     * Adds experience and pays for as many levels as it covers. At the maximum level the surplus is
     * kept rather than thrown away. A negative level never changes.
     *
     * @return the number of levels gained
     */
    public int addExp(int amount) {
        this.exp += amount;

        int levelsGained = 0;
        while (this.level >= 0 && this.level < MAXIMUM_LEVEL && this.exp >= this.getExpNeeded()) {
            this.exp -= this.getExpNeeded();
            this.level++;
            levelsGained++;
        }
        return levelsGained;
    }

    /** How far the experience bar is filled, from 0 to 1. */
    public float getProgress() {
        return Math.min(1F, (float) this.exp / this.getExpNeeded());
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