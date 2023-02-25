package com.noah.mg.cosmetics;

import com.noah.mg.util.particle.ParticleEffect;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CosmeticWell extends BukkitRunnable {

    @AllArgsConstructor
    public enum WishType {

        NORMAL("Normal", "Can a wish ever really be normal?", 10000),
        LUCKY("Lucky", "Roll the dice! Roll the dice!", 20000),
        LEGENDARY("Legendary", "They will talk about this wish for ages. Legends never die.", 50000);

        private String name;
        private String description;
        private int cost;

    }

    private boolean active;
    private Location location;

    private boolean up;
    private double height;
    private int index;
    private double increment = 0.5;
    private List<Pair<Double, Double>> points;


    public CosmeticWell(Location location) {
        this.location = location;
        this.up = true;
        this.index = 0;

        int amount = 15;
        int radius = 3;
        this.points = new ArrayList<>();
        for (double i = 0; i < (2 * Math.PI); i += ((2 * Math.PI) / amount)) this.points.add(Pair.of(radius * Math.cos(i), radius * Math.sin(i)));
    }

    @Override
    public void run() {
        if (this.height < -1) this.up = true;
        if (this.height > 3) this.up = false;

        if (this.index >= this.points.size()) {
            if (this.up) this.height += this.increment;
            else this.height -= this.increment;
            this.index = 0;
        }

        Pair<Double, Double> point = getPoint(this.up ? (this.index): (this.points.size() - this.index));
        this.location.getWorld().spawnParticle(Particle.CLOUD, this.location.clone().add(point.getLeft(), this.height, point.getRight()), 0);

        this.index++;
    }

    private Pair<Double, Double> getPoint(int i) {
        if (i < 0) return this.points.get(this.points.size() + i);
        if (i >= this.points.size()) return this.points.get(i - this.points.size());
        return this.points.get(i);
    }


//    @EventHandler(ignoreCancelled = true)
//    public void onDrop(PlayerDropItemEvent event) {
//        Player player = event.getPlayer();
//        Item item = event.getItemDrop();
//    }

}
