package com.noah.mg.util.particle.set;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Particle;
import org.bukkit.util.Vector;

public class ParticleSets {

    public static final ParticleSet FIREWORK_SPARK_CIRCLE = new ParticleSet(Particle.FIREWORK, 20, () -> {
        List<Vector> particles = new ArrayList<>();
        for (int i = 0; i < 72; ++i) {
            double radians = Math.toRadians(i * 5);
            double x = Math.cos(radians);
            double z = Math.sin(radians);
            particles.add(new Vector(x, 0, z));
        }
        return particles;
    });
}
