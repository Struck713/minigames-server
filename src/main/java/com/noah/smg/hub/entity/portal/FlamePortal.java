package com.noah.smg.hub.entity.portal;

import com.noah.smg.Hub;
import com.noah.smg.util.particle.ValuedParticle;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;

public class FlamePortal {
    private Location location;
    private BukkitTask task;
    private ArrayList<ValuedParticle> particles;

    public FlamePortal(final Location location) {
        this.location = location;
        this.particles = new ArrayList<ValuedParticle>();
    }

    public void loop(final Hub hub) {
        final Particle effect = Particle.FLAME;
        double radius = 1.0;
        final double a = 0.2;
        final double b = 0.05;
        for (int i = 0; i < 90; ++i) {
            final double constant = i * 4;
            final double radians = Math.toRadians(constant);
            final double x = Math.cos(radians) * radius;
            final double y = Math.sin(radians) * radius;
            final Location newLocation = this.location.clone().add(x, y, 0.0);
            this.particles.add(new ValuedParticle(newLocation, effect, 25));
            radius = a + b * (radians * 3.0);
        }
        this.task = new BukkitRunnable() {
            int value = 0;

            public void run() {
                for (final ValuedParticle particle : FlamePortal.this.particles) {
                    particle.play();
                }
                final ValuedParticle particle2 = FlamePortal.this.particles.get(this.value);
                particle2.play();
                ++this.value;
                if (this.value >= FlamePortal.this.particles.size() - 1) {
                    this.value = 0;
                }
            }
        }.runTaskTimer((Plugin) hub, 0L, 1L);
    }
}
