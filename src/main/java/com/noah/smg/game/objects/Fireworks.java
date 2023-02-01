package com.noah.smg.game.objects;

import com.noah.smg.game.map.MapPoint;
import com.noah.smg.util.ServerConstants;
import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class Fireworks extends BukkitRunnable {

    private int timer;

    public Fireworks() {
        this.timer = 4;
    }

    @Override
    public void run() {
        Random random = new Random();
        World gameLobbyWorld = Bukkit.getWorld(ServerConstants.GAMELOBBY_WORLD);
        for (MapPoint fireworkPoint : ServerConstants.GAMELOBBY_FIREWORK_SPAWNS) {
            Location location = fireworkPoint.toLocation(gameLobbyWorld);
            Firework firework = gameLobbyWorld.spawn(location, Firework.class);
            FireworkMeta meta = firework.getFireworkMeta();
            meta.setPower(random.nextInt(2));
            meta.addEffect(FireworkEffect.builder()
                    .withColor(Color.GREEN, Color.LIME, Color.WHITE, Color.GRAY)
                    .with(random.nextBoolean() ? FireworkEffect.Type.BALL : FireworkEffect.Type.BALL_LARGE)
                    .withTrail()
                    .withFlicker()
                    .build()
            );
            firework.setFireworkMeta(meta);
        }

        if (timer <= 0) {
            timer = 4;
            this.cancel();
            return;
        }
        timer--;
    }

}