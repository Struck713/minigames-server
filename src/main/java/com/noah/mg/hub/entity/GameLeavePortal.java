package com.noah.mg.hub.entity;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Villager;
import org.bukkit.scheduler.BukkitTask;

import com.noah.mg.Hub;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.world.EntityUtil;

public class GameLeavePortal extends Portal {

    private PlayerTransport playerTransport;
    private BukkitTask task;

    private ArmorStand header;
    private LivingEntity entity;

    public GameLeavePortal(Hub plugin, PlayerTransport playerTransport, Location location) {
        super(plugin, location);
        this.playerTransport = playerTransport;
    }

    @Override
    public void spawn() {
        Location location = this.getLocation();
        final World world = location.getWorld();
        final Location stands = location.clone().add(0.0, 0.5, 0.0);
        this.header = EntityUtil.spawnStand(stands, ChatColor.RED + ChatColor.BOLD.toString() + "Leave");

        this.entity = world.spawn(location, Villager.class);
        this.entity.setRemoveWhenFarAway(false);
        this.entity.setCollidable(false);
        this.entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);

        this.task = this.startSparks();
    }

    @Override
    public void activate(SlimePlayer playerData) {
        this.playerTransport.sendToHub(playerData);
    }

    @Override
    public boolean isEntity(Entity entity) {
        return entity.getUniqueId().equals(this.entity.getUniqueId());
    }

    @Override
    public void destroy() {
        this.task.cancel();
        EntityUtil.kill(this.header);
        EntityUtil.kill(this.entity);
    }
}
