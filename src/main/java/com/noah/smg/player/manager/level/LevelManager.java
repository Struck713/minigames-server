package com.noah.smg.player.manager.level;

import com.noah.smg.util.Lang;
import com.noah.smg.util.player.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;

public class LevelManager {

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

    private UUID uuid;
    private int exp;
    private int level;

    public LevelManager(UUID uuid, int level, int exp) {
        this.uuid = uuid;
        this.level = level;
        this.exp = exp;
    }

    public void levelUp() {

        if (getLevel() <= -1) {
            return;
        }

        Player bukkitPlayer = Bukkit.getPlayer(uuid);
        int exp = this.exp;
        int level = getLevel();

        while (exp >= getExp(level)) {
            exp = (int) (exp - getExp(level));
            level++;
        }
        if (level > 100) {
            level = 100;
        }
        if (level > this.level && level != 0) {
            bukkitPlayer.sendMessage(Lang.DIVIDER);
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(ChatColor.GREEN + ChatColor.BOLD.toString() + "Level up!");
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(ChatColor.GRAY + "You are now " + ChatColor.WHITE + "Level " + level + ChatColor.GRAY + "!");
            bukkitPlayer.sendMessage(ChatColor.GRAY + "You need " + ChatColor.WHITE + getExp(level) + " exp" + ChatColor.GRAY + " to get to the next level.");
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(Lang.DIVIDER);
            SoundUtil.send(bukkitPlayer, Sound.ENTITY_PLAYER_LEVELUP);

            this.exp = 0;
        }
        this.level = level;

        bukkitPlayer.setExp((float) (1.0D * exp / getExp(level)));
        bukkitPlayer.setLevel(level);

    }

    public UUID getUUID() {
        return uuid;
    }

    public int getExp() {
        return exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
    }

    public int getLevel() {
        return level;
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

    public void setLevel(int level) {
        this.level = level;
    }

}