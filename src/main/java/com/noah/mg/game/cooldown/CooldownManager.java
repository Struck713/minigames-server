package com.noah.mg.game.cooldown;

import com.noah.mg.game.Game;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import org.bukkit.ChatColor;
import org.bukkit.Sound;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private Game game;
    private Map<UUID, Cooldown> cooldowns;
    private int scale;
    private ChatColor full;
    private ChatColor left;

    /**
     * Create a cooldown manager for a game. You can customize it too.
     * 
     * @param game the {@link Game}
     * @param scale the scale (amount of boxes)
     * @param full the color for full boxes
     * @param left the color for empty boxes
     */
    public CooldownManager(Game game, int scale, ChatColor full, ChatColor left) {
        this.cooldowns =  new HashMap<>();
        this.game = game;
        this.scale = scale;
        this.full = full;
        this.left = left;
    }

    /*
     * This is just the updater for the cooldown, needs to be called
     * in update.
     */
    public void update() {
        this.game.getPlayers().forEach(player -> {
            UUID uuid = player.getUUID();
            if (!this.cooldowns.containsKey(uuid)) return;

            Cooldown cooldown = this.cooldowns.get(uuid);
            if (cooldown.isDone()) {
                this.cooldowns.remove(uuid);
                player.sendMessage(Lang.get("Cooldown", "You can now use %s.", cooldown.getName()));
                SoundUtil.send(player, Sound.BLOCK_NOTE_BLOCK_PLING, 2f, 1f);
                return;
            }

            cooldown.run();
            TitleUtil.sendActionBar(player, cooldown.display(this.full, this.left));
        });
    }

    /**
     * Initialize a cooldown for a {@link SlimePlayer}
     * 
     * @param player the {@link SlimePlayer}
     * @param name the cooldown name
     * @param time the time (in seconds)
     */
    public void add(SlimePlayer player, String name, int time) {
        this.cooldowns.put(player.getUUID(), new Cooldown(name, time, this.scale));
    }

    /**
     * Check if a player is cooling down
     * 
     * @param player the {@link SlimePlayer}
     * @return if the player is cooling down or not
     */
    public boolean is(SlimePlayer player) {
        return this.cooldowns.containsKey(player.getUUID());
    }

    /**
     * Drop a player's cooldown without telling them it is over
     *
     * @param player the {@link SlimePlayer}
     */
    public void remove(SlimePlayer player) {
        this.cooldowns.remove(player.getUUID());
    }

    public void reset() {
        this.cooldowns.clear();
    }

}
