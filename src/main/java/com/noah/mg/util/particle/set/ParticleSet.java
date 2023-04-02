package com.noah.mg.util.particle.set;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Getter
@Setter
public class ParticleSet {

    private List<Vector> relative;
    private Particle particle;
    private int range;
    private int speed;
    private int amount;

    public ParticleSet(Particle particle, int range, Supplier<List<Vector>> generator) {
        this.relative = generator.get();
        this.particle = particle;
        this.range = range;
        this.amount = 1;
    }

    public void play(Location center, int index) {
        center = center.clone().add(this.relative.get(index % this.size()));
        for (Player player : center.getWorld().getPlayers()) {
            player.spawnParticle(this.particle, center, this.amount, 0, 0, 0, this.speed);
        }
    }

    public void playAll(Location center) {
       for (int i = 0; i < this.size(); i++) this.play(center, i);
    }

    public int size() {
        return this.relative.size();
    }

}
