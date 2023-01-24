package com.noah.smg.game.portal;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.particle.ValuedParticle;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;

public class GameLeavePortal implements Listener {
    private Location location;
    private GameHandler gameHandler;
    private PlayerDataManager playerManager;
    private BukkitTask task;
    private LivingEntity entity;
    private ArmorStand header;
    private ArrayList<ValuedParticle> particles;

    public GameLeavePortal(final Location location, final GameHandler gameHandler, final PlayerDataManager playerManager) {
        this.location = location;
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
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

        final ArrayList<LivingEntity> ent = gameHandler.getSpawnedEntities();
        ent.add(this.header);
        ent.add(this.entity);
        this.particles = new ArrayList<ValuedParticle>();
    }

    public void loop(final Hub hub) {
        hub.registerEvents(this);
        final Particle effect = Particle.FIREWORKS_SPARK;
        final int radius = 1;
        for (int i = 0; i < 72; ++i) {
            final double radians = Math.toRadians(i * 5);
            final double x = Math.cos(radians) * radius;
            final double z = Math.sin(radians) * radius;
            final Location newLocation = this.location.clone().add(x, 0.0, z);
            this.particles.add(new ValuedParticle(newLocation, effect, 25));
        }
        this.task = new BukkitRunnable() {
            int value = 0;

            public void run() {
                final ValuedParticle particle = GameLeavePortal.this.particles.get(this.value);
                particle.play();
                ++this.value;
                if (this.value >= GameLeavePortal.this.particles.size()) {
                    this.value = 0;
                }
            }
        }.runTaskTimer((Plugin) hub, 0L, 1L);
    }

    @EventHandler
    public void onMove(final PlayerMoveEvent event) {
        final Player player = event.getPlayer();
        final Location location = player.getLocation();
        if (this.location.getWorld() != location.getWorld()) {
            return;
        }
        if (this.location.distance(location) < 1.0) {
            final PlayerData connectedPlayer = this.playerManager.getByPlayer(player);
            this.gameHandler.leave(connectedPlayer);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entityDamaged = event.getEntity();
        if (!(entityDamaged instanceof LivingEntity)) return;
        LivingEntity livingEntity = (LivingEntity) entityDamaged;
        if (!this.entity.equals(livingEntity)) return;
        event.setCancelled(true);
    }
}
