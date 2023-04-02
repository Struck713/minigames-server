package com.noah.mg.util.particle.set;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class ParticleSets {

    public static final ParticleSet FIREWORK_SPARK_CIRCLE = new ParticleSet(Particle.FIREWORKS_SPARK, 20, () -> {
        List<Vector> particles = new ArrayList<>();
        for (int i = 0; i < 72; ++i) {
            double radians = Math.toRadians(i * 5);
            double x = Math.cos(radians);
            double z = Math.sin(radians);
            particles.add(new Vector(x, 0, z));
        }
        return particles;
    });

    public static final ParticleSet FLAME_SPINNER = new ParticleSet(Particle.FLAME, 20, () -> {
        List<Vector> particles = new ArrayList<>();
        double radius = 1.0;
        final double a = 0.2;
        final double b = 0.05;
        for (int i = 0; i < 90; ++i) {
            final double constant = i * 4;
            final double radians = Math.toRadians(constant);
            final double x = Math.cos(radians) * radius;
            final double y = Math.sin(radians) * radius;
            particles.add(new Vector(x, y, 0));
            radius = a + b * (radians * 3.0);
        }
        return particles;
    });



}
