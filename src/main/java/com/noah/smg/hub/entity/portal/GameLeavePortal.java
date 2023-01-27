package com.noah.smg.hub.entity.portal;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.particle.ValuedParticle;
import com.noah.smg.util.world.EntityUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Villager;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class GameLeavePortal extends Portal {

    private List<ValuedParticle> particles;
    private GameHandler gameHandler;
    private BukkitTask task;

    private ArmorStand header;
    private LivingEntity entity;

    public GameLeavePortal(Hub plugin, GameHandler gameHandler, Location location) {
        super(plugin, location);
        this.gameHandler = gameHandler;
    }

    @Override
    public void spawn() {
        Location location = this.getLocation();
        final World world = location.getWorld();
        final Location stands = location.clone().add(0.0, 0.5, 0.0);
        (this.header = (ArmorStand) world.spawn(stands, (Class) ArmorStand.class)).setVisible(false);
        this.header.setGravity(false);
        this.header.setCustomNameVisible(true);
        this.header.setCustomName(ChatColor.RED + ChatColor.BOLD.toString() + "Leave");

        this.entity = world.spawn(location, Villager.class);
        this.entity.setRemoveWhenFarAway(false);
        this.entity.setCollidable(false);
        this.entity.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(0);

        this.particles = new ArrayList<>();
        Particle effect = Particle.FIREWORKS_SPARK;
        final int radius = 1;
        for (int i = 0; i < 72; ++i) {
            double radians = Math.toRadians(i * 5);
            double x = Math.cos(radians) * radius;
            double z = Math.sin(radians) * radius;
            Location newLocation = this.getLocation().clone().add(x, 0.0, z);
            this.particles.add(new ValuedParticle(newLocation, effect, 25));
        }

        this.task = new BukkitRunnable() {

            int value = 0;

            public void run() {
                final ValuedParticle particle = particles.get(this.value);
                particle.play();
                ++this.value;
                if (this.value >= particles.size()) {
                    this.value = 0;
                }
            }
        }.runTaskTimer(this.getPlugin(), 0L, 1L);
    }

    @Override
    public void activate(PlayerData playerData) {
        this.gameHandler.leave(playerData);
    }

    @Override
    public boolean isEntity(Entity entity) {
        return entity.equals(this.entity);
    }

    @Override
    public void destroy() {
        this.task.cancel();
        EntityUtil.kill(this.header);
        EntityUtil.kill(this.entity);
    }
}
