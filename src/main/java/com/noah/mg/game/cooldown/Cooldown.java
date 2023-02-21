package com.noah.mg.game.cooldown;

import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

public class Cooldown {

    private String name;

    private int scale;
    private int time;
    private int max;

    public Cooldown(String name, int max, int scale) {
        this.name = name;
        this.scale = scale;
        this.time = max;
        this.max = max;
    }

    public void run() {
        this.time--;
    }

    public String display(ChatColor full, ChatColor left) {
        int percent = (int) ((this.time / (double) this.max) * this.scale);
        int overallPercent = this.scale - percent;

        final String timeLeft = StringUtils.repeat("▬", percent);
        final String overall = StringUtils.repeat("▬", overallPercent);
        return ChatColor.WHITE + this.name + ChatColor.GRAY + " | " + full + timeLeft + left + overall + ChatColor.GRAY + " | " + ChatColor.WHITE + this.time + "s";
    }

    public int getTimeLeft() {
        return this.time;
    }

    public boolean isDone() {
        return this.time <= 0;
    }

}
