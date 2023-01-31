package com.noah.smg.game.games.dogfight;

import com.noah.smg.player.data.PlayerData;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

@AllArgsConstructor
public class DogfightFlightCheck extends BukkitRunnable {

    private Dogfight game;

    @Override
    public void run() {
        for (PlayerData data : game.getAlive()) {
            Player bukkitPlayer = data.toBukkit();
            if (!bukkitPlayer.isGliding()) {
                bukkitPlayer.setFoodLevel(20);
                return;
            }

            int food = bukkitPlayer.getFoodLevel();
            if (food <= 0) {
                bukkitPlayer.damage(1);
                continue;
            }
            bukkitPlayer.setFoodLevel(food - 1);
        }
    }
}
