package com.noah.smg.player.manager;

import com.noah.smg.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;

public class LevelManager {

    public static double getExp(int level) {
        return level + 300.0D * Math.pow(6.0D, level / 30) / 4.0D - 25.0D;
    }

    private UUID uuid;
    private int exp;
    private int level;

    public LevelManager(UUID uuid, int level, int exp) {
        this.uuid = uuid;
        this.level = level;
        this.exp = exp;
    }

    public boolean canLevelUp() {
        return true;
    }

    public void levelUp() {

        Player bukkitPlayer = Bukkit.getPlayer(uuid);

        int exp = this.exp;
        int level = 0;

        while (exp >= getExp(level)) {
            exp = (int) (exp - getExp(level));
            level++;
        }
        if (exp < 0) {
            level = -1;
        }
        if (level > 100) {
            level = 100;
        }
        if (level > this.level && level != 0) {
            String divider = ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + "-------------------------------------------";
            bukkitPlayer.sendMessage(divider);
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(ChatColor.GREEN + ChatColor.BOLD.toString() + "Level up!");
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(ChatColor.GRAY + "You are now " + ChatColor.WHITE + "Level " + level + ChatColor.GRAY + "!");
            bukkitPlayer.sendMessage(ChatColor.GRAY + "You need " + ChatColor.WHITE + getExp(level) + " exp" + ChatColor.GRAY + " to get to the next level.");
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(divider);
            SoundUtil.send(bukkitPlayer, Sound.ENTITY_PLAYER_LEVELUP);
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

    public void setLevel(int level) {
        this.level = level;
    }

}