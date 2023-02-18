package com.noah.mg.game.games.dogfight;

import com.noah.mg.player.data.PlayerData;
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
            int food = bukkitPlayer.getFoodLevel();
            if (bukkitPlayer.isGliding()) {
                if (food < 20) bukkitPlayer.setFoodLevel(food + 1);
                continue;
            }

            if (food <= 0) {
                bukkitPlayer.damage(1);
                continue;
            }

            bukkitPlayer.setFoodLevel(food - 1);
        }
    }
}
