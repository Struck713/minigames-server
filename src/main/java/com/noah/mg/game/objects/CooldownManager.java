package com.noah.mg.game.objects;

import com.noah.mg.game.Game;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.Sound;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    public static class Cooldown {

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
            int percent = (int) ((this.time / (double)this.max) * this.scale);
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

    private Game game;
    private Map<UUID, Cooldown> cooldowns;
    private int scale;
    private ChatColor full;
    private ChatColor left;

    public CooldownManager(Game game, int scale, ChatColor full, ChatColor left) {
        this.cooldowns =  new HashMap<>();
        this.game = game;
        this.scale = scale;
        this.full = full;
        this.left = left;
    }

    public void update() {
        this.game.getPlayers().forEach(player -> {
            UUID uuid = player.getUUID();
            if (!this.cooldowns.containsKey(uuid)) return;

            Cooldown cooldown = this.cooldowns.get(uuid);
            if (cooldown.isDone()) {
                this.cooldowns.remove(uuid);
                SoundUtil.send(player, Sound.BLOCK_NOTE_BLOCK_PLING, 2f, 1f);
                return;
            }

            cooldown.run();
            TitleUtil.sendActionBar(player, cooldown.display(this.full, this.left));
        });
    }

    public void add(PlayerData player, String name, int time) {
        this.cooldowns.put(player.getUUID(), new Cooldown(name, time, this.scale));
    }

    public boolean is(PlayerData player) {
        return this.cooldowns.containsKey(player.getUUID());
    }

    public void reset() {
        this.cooldowns.clear();
    }

}
