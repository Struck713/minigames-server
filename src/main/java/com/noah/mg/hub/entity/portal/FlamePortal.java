package com.noah.mg.hub.entity.portal;

import com.noah.mg.Hub;
import com.noah.mg.util.particle.set.ParticleSets;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;

public class FlamePortal {

    private Location location;
    private BukkitTask task;

    public FlamePortal(final Location location) {
        this.location = location;
    }

    public void loop(final Hub hub) {
        this.task = new BukkitRunnable() {
            int value = 0;

            public void run() {
                ParticleSets.FLAME_SPINNER.playAll(FlamePortal.this.location);
                ParticleSets.FLAME_SPINNER.play(FlamePortal.this.location, this.value);
                if (this.value >= ParticleSets.FLAME_SPINNER.size() - 1) this.value = 0;
            }
        }.runTaskTimer(hub, 0L, 1L);
    }
}
