package com.noah.smg.game.portal;

import com.noah.smg.Hub;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class PortalManager implements Listener {

    private List<Portal> portals;
    private Hub plugin;
    private PlayerDataManager playerManager;
    private BukkitTask task;

    public PortalManager(Hub plugin, PlayerDataManager playerManager) {
        this.portals = new ArrayList<>();
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.task = new BukkitRunnable() {

            @Override
            public void run() {
                portals.forEach(portal -> {
                    Location portalLocation = portal.getLocation();
                    Bukkit.getOnlinePlayers().forEach(player -> {
                        Location location = player.getLocation();
                        if (!portalLocation.getWorld().equals(player.getWorld())) return;
                        if (portalLocation.distance(location) > 1.0) return;
                        if (!portal.isActive()) {
                            player.sendMessage(Lang.get("Game", ChatColor.GRAY + "This game is currently " + ChatColor.RED + "inactive" + ChatColor.GRAY + "."));
                            return;
                        }

                        PlayerData playerData = playerManager.getByPlayer(player);
                        portal.activate(playerData);
                    });
                });
            }
        }.runTaskTimer(this.plugin, 0L, 10L);
        this.plugin.registerEvents(this);
    }

    public void create(Portal portal) {
        portal.spawn();
        this.portals.add(portal);
    }

    public void clean() {
        this.task.cancel();
        this.portals.forEach(Portal::delete);
        this.portals.clear();
    }

    @EventHandler
    public void onClick(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity entity = event.getRightClicked();
        if (!(entity instanceof LivingEntity)) return;
        LivingEntity livingEntity = (LivingEntity) entity;
        Portal portal = this.portals.stream()
                .filter(iter -> iter.isEntity(livingEntity))
                .findFirst()
                .orElse(null);
        if (portal == null) return;

        PlayerData playerData = this.playerManager.getByPlayer(player);
        portal.onClick(playerData);
    }

    @EventHandler
    public void onBurn(EntityCombustEvent event) {
        Entity entity = event.getEntity();
        if (!this.portals.stream().anyMatch(iter -> iter.isEntity(entity))) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onTarget(EntityTargetEvent event) {
        Entity entity = event.getEntity();
        if (!this.portals.stream().anyMatch(iter -> iter.isEntity(entity))) return;
        EntityTargetEvent.TargetReason reason = event.getReason();
        if (reason != EntityTargetEvent.TargetReason.CLOSEST_PLAYER) return;
        event.setCancelled(true);
    }

    public void onDie(EntityDeathEvent event) {
        Entity entity = event.getEntity();
        if (!this.portals.stream().anyMatch(iter -> iter.isEntity(entity))) return;
        event.getDrops().clear();
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entityDamaged = event.getEntity();
        if (!(entityDamaged instanceof LivingEntity)) return;
        LivingEntity livingEntity = (LivingEntity) entityDamaged;
        if (!this.portals.stream().anyMatch(iter -> iter.isEntity(livingEntity))) return;
        event.setCancelled(true);
    }

}
