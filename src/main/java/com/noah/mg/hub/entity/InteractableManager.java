package com.noah.mg.hub.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPoseChangeEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import com.noah.mg.Hub;
import com.noah.mg.hub.entity.portal.Portal;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;

public class InteractableManager implements Listener {

    private List<Interactable> interactables;
    private PlayerManager playerManager;
    private BukkitTask task;

    public InteractableManager(Hub plugin, PlayerManager playerManager) {
        this.interactables = new ArrayList<>();
        this.playerManager = playerManager;
        this.task = new BukkitRunnable() {

            @Override
            public void run() {
                interactables.stream()
                    .filter(inter -> inter instanceof Portal)
                    .forEach(interactable -> {
                        Portal portal = (Portal) interactable;
                        Location portalLocation = portal.getLocation();
                        Bukkit.getOnlinePlayers().forEach(player -> {
                            Location location = player.getLocation();
                            if (!portalLocation.getWorld().equals(player.getWorld())) return;
                            if (portalLocation.distanceSquared(location) > 1.0) return;
                            if (!portal.isActive()) {
                                player.sendMessage(Lang.wrong("Game", "This game is currently %s.", "inactive"));
                                return;
                            }

                            SlimePlayer playerData = playerManager.getByPlayer(player);
                            if (playerData != null) portal.activate(playerData);
                        });
                    });
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    public void create(Interactable interactable) {
        interactable.spawn();
        this.interactables.add(interactable);
    }

    public void clean() {
        this.task.cancel();
        this.interactables.forEach(Interactable::destroy);
        this.interactables.clear();
    }

    @EventHandler
    public void onClick(PlayerInteractEntityEvent event) {
        if (!event.getHand().equals(EquipmentSlot.HAND)) return; // only main hand

        Player player = event.getPlayer();
        Entity entity = event.getRightClicked();
        if (!(entity instanceof LivingEntity)) return;

        LivingEntity livingEntity = (LivingEntity) entity;
        Interactable interactable = this.interactables.stream()
                .filter(iter -> iter.isEntity(livingEntity))
                .findFirst()
                .orElse(null);

        if (interactable == null) return;

        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData != null) interactable.onClick(playerData);
    }

    @EventHandler
    public void onBurn(EntityCombustEvent event) {
        Entity entity = event.getEntity();
        if (!this.interactables.stream().anyMatch(iter -> iter.isEntity(entity))) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onTarget(EntityTargetEvent event) {
        Entity entity = event.getEntity();
        if (!this.interactables.stream().anyMatch(iter -> iter.isEntity(entity))) return;
        EntityTargetEvent.TargetReason reason = event.getReason();
        if (reason != EntityTargetEvent.TargetReason.CLOSEST_PLAYER) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onDie(EntityDeathEvent event) {
        // Mobs in game maps are already covered by the mob drops game rule set when a map loads.
        // Players stay here because nothing else stops them dropping their items.
        Entity entity = event.getEntity();
        if (!(entity instanceof Player) && this.interactables.stream().noneMatch(iter -> iter.isEntity(entity))) return;
        event.getDrops().clear();
        event.setDroppedExp(0);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity)) return;
        if (!this.interactables.stream().anyMatch(iter -> iter.isEntity(entity))) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onVelocity(EntityPoseChangeEvent event) {
        if (event.getPose() != Pose.LONG_JUMPING) return;
        event.getEntity().setVelocity(new Vector(0, 0, 0));
    }

    public <T extends Interactable> List<T> ofClass(Class<T> x) {
        return this.interactables.stream()
                .filter(interactable -> interactable.getClass().isAssignableFrom(x))
                .map(interactable -> (T)interactable)
                .collect(Collectors.toList());
    }

}
