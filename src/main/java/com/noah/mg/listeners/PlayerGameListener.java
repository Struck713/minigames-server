package com.noah.mg.listeners;

import com.noah.mg.Hub;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameManager;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.StatisticsManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.projectiles.ProjectileSource;

import java.util.List;

public class PlayerGameListener implements Listener {

    public enum ClickType {
        LEFT, RIGHT;
    }

    private Hub hub;
    private PlayerManager playerManager;
    private GameManager gameManager;
    private StatisticsManager statisticsManager;

    public PlayerGameListener(Hub hub, PlayerManager playerManager, GameManager gameManager, StatisticsManager statisticsManager) {
        this.hub = hub;
        this.playerManager = playerManager;
        this.gameManager = gameManager;
        this.statisticsManager = statisticsManager;
        hub.registerEvents(this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerHit(EntityDamageByEntityEvent event) {
        Entity damagedEntity = event.getEntity();
        Entity damagerEntity = event.getDamager();
        if (!(damagerEntity instanceof Player)) return;

        Player damager = (Player) damagerEntity;
        SlimePlayer damagerPlayerData = this.playerManager.getByPlayer(damager);
        if (damagerPlayerData == null) return;
        if (!damagerPlayerData.isGame()) return;

        Game game = damagerPlayerData.getGame();
        if (game.getState() != Game.State.STARTED) {
            event.setCancelled(true);
            return;
        }

        double damage = event.getDamage();
        if (damagedEntity instanceof Player) {
            Player damaged = (Player) damagedEntity;
            SlimePlayer damagedPlayerData = this.playerManager.getByPlayer(damaged);
            if (damagedPlayerData == null) return;
            if (!game.equals(damagedPlayerData.getGame())) return;

            if (damaged.getHealth() - damage <= 0) {
                game.playerDeath(damagedPlayerData, damagerPlayerData);
                game.kill(damagedPlayerData, "died by the hand of " + ChatColor.WHITE + damager.getName() + ChatColor.GRAY + ".");
                event.setCancelled(true);
                return;
            }

            boolean cancelled = game.playerDamage(damagedPlayerData, damagerPlayerData, damage);
            event.setCancelled(cancelled);
            return;
        }

        if (damagedEntity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) damagedEntity;

            if (livingEntity.getHealth() - event.getDamage() <= 0) {
                event.setCancelled(game.entityDeath(damagerPlayerData, livingEntity));
                return;
            }

            event.setCancelled(game.entityDamage(damagerPlayerData, livingEntity, damage));
        }

    }

    @EventHandler(ignoreCancelled = true)
    public void onSwing(PlayerAnimationEvent event) {
        if (event.getAnimationType() != PlayerAnimationType.ARM_SWING) return;

        SlimePlayer playerData = this.playerManager.getByPlayer(event.getPlayer());
        if (playerData == null || !playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) return;
        if (!game.getAlive().contains(playerData)) return;

        game.playerSwing(playerData);
    }

    @EventHandler(ignoreCancelled = true)
    public void onChangeHeldItem(PlayerItemHeldEvent event) {
        SlimePlayer playerData = this.playerManager.getByPlayer(event.getPlayer());
        if (playerData == null || !playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) return;
        if (!game.getAlive().contains(playerData)) return;

        game.playerChangeHeldItem(playerData);
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.RIGHT_CLICK_AIR) return;

        SlimePlayer playerData = this.playerManager.getByPlayer(event.getPlayer());
        if (playerData == null || !playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) return;

        game.playerRightClick(playerData);
    }

    @EventHandler
    public void onEntityInteract(EntityInteractEvent event) {
        Block block = event.getBlock();
        if (block == null) return;
        Material material = block.getType();
        if (material != Material.WARPED_PRESSURE_PLATE) return;

        Entity entity = event.getEntity();
        if (!(entity instanceof Vehicle)) return;

        Vehicle vehicle = (Vehicle) entity;
        List<Entity> passengers = vehicle.getPassengers();
        if (passengers.isEmpty()) return;

        Entity passenger = passengers.get(0);
        if (!(passenger instanceof Player)) return;

        Player player = (Player) passenger;
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) return;
//        if (!game.getAlive().contains(playerData)) {
//            event.setCancelled(true);
//            return;
//        }

        boolean cancelled = game.playerInteractAtBlock(playerData, block);
        event.setCancelled(cancelled);
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof TNTPrimed)) return;
        TNTPrimed tntPrimed = (TNTPrimed) entity;
        event.setCancelled(true);

        Entity sourceEntity = tntPrimed.getSource();
        if (!(sourceEntity instanceof Player)) return;

        Player player = (Player) sourceEntity;
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) return;

        Location location = entity.getLocation();
        Firework firework = location.getWorld().spawn(location, Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.setPower(0);
        meta.addEffect(FireworkEffect.builder()
                .withColor(Color.GREEN, Color.LIME, Color.WHITE, Color.GRAY)
                .with(FireworkEffect.Type.BALL_LARGE)
                .withTrail()
                .withFlicker()
                .build()
        );
        firework.setFireworkMeta(meta);
        firework.detonate();

        tntPrimed.getNearbyEntities(4, 4, 4).stream()
                .filter(ent -> ent instanceof Player)
                .map(ent -> (Player)ent)
                .forEach(ent -> ent.damage(4, player));

    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player)) return;
        SlimePlayer player = this.playerManager.getByPlayer((Player) entity);

        if (!player.isGame()) return;

        Game game = player.getGame();
        if (!game.getAlive().contains(player)) {
            event.setCancelled(true);
            return;
        }

        Item item = event.getItem();
        event.setCancelled(game.playerPickupItem(player, item));
    }


    @EventHandler
    public void onProjectile(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        ProjectileSource source = projectile.getShooter();
        if (!(source instanceof Player)) return;

        Player player = (Player)source;
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        boolean cancelled = game.playerLaunchProjectile(playerData, projectile);
        event.setCancelled(cancelled);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        ProjectileSource source = projectile.getShooter();
        if (!(source instanceof Player)) return;

        Player player = (Player)source;
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        boolean cancelled;

        Block blockHit = event.getHitBlock();
        Entity entityHit = event.getHitEntity();
        if (entityHit != null) cancelled = game.playerHitProjectile(playerData, projectile, entityHit, null);
        else cancelled = game.playerHitProjectile(playerData, projectile,null, blockHit);

        event.setCancelled(cancelled);
    }

}
