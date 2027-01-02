package com.noah.mg.hub.entity;

import java.util.List;
import com.noah.mg.Hub;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.TrigUtil;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

@Getter
public abstract class Portal implements Interactable {

    private static final List<Vector> SPARK_RING = TrigUtil.unitCircle(72);

    private Hub plugin;
    private boolean active = true;
    private Location location;

    public Portal(Hub plugin, Location location) {
        this.plugin = plugin;
        this.location = location;
    }

    public abstract void activate(SlimePlayer playerData);
    public abstract void spawn();
    public abstract void destroy();

    /** Sends one spark after another around the portal, until the task is cancelled. */
    protected BukkitTask startSparks() {
        return new BukkitRunnable() {
            private int next = 0;

            @Override
            public void run() {
                Location spark = Portal.this.location.clone().add(SPARK_RING.get(this.next));
                spark.getWorld().getPlayers().forEach(player -> player.spawnParticle(Particle.FIREWORK, spark, 1, 0, 0, 0, 0));
                this.next = (this.next + 1) % SPARK_RING.size();
            }
        }.runTaskTimer(this.plugin, 0L, 1L);
    }

    public boolean isEntity(Entity entity) { return false; }
    public void onClick(SlimePlayer playerData) {}

    public void setActive(boolean active) {
        this.active = active;
    }

}
