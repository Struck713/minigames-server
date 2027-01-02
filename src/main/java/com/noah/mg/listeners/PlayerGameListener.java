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
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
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

    // The only handler of damage to players, so that no second one can undo its decision.
    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        SlimePlayer attacker = this.findAttacker(event);
        if (attacker != null && attacker.isGame() && attacker.getGame().getState() != Game.State.STARTED) {
            event.setCancelled(true);
            return;
        }

        Entity damaged = event.getEntity();
        if (damaged instanceof Player player) this.onPlayerDamaged(event, player, attacker);
        else if (damaged instanceof LivingEntity livingEntity) this.onEntityDamaged(event, livingEntity, attacker);
    }

    private SlimePlayer findAttacker(EntityDamageEvent event) {
        if (!(event instanceof EntityDamageByEntityEvent byEntity)) return null;
        if (!(byEntity.getDamager() instanceof Player damager)) return null;
        return this.playerManager.getByPlayer(damager);
    }

    private void onPlayerDamaged(EntityDamageEvent event, Player player, SlimePlayer attacker) {
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) return;

        if (!playerData.isGame()) {
            event.setDamage(0.0);
            event.setCancelled(true);
            return;
        }

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) {
            event.setCancelled(true);
            return;
        }

        SlimePlayer gameAttacker = attacker != null && game.equals(attacker.getGame()) ? attacker : null;
        boolean prevented = switch (DamageRules.hookFor(gameAttacker != null, event.getCause())) {
            case ATTACKED -> game.playerDamage(playerData, gameAttacker, event.getDamage());
            case UNATTACKED -> game.playerDamage(playerData, event.getDamage());
            case NONE -> false;
        };

        switch (DamageRules.resolve(prevented, player.getHealth(), event.getFinalDamage())) {
            case PREVENT -> event.setCancelled(true);
            case KILL -> {
                game.kill(playerData, gameAttacker == null
                        ? "died."
                        : "died by the hand of " + ChatColor.WHITE + gameAttacker.getName() + ChatColor.GRAY + ".");
                event.setCancelled(true);
            }
            case ALLOW -> {}
        }
    }

    private void onEntityDamaged(EntityDamageEvent event, LivingEntity livingEntity, SlimePlayer attacker) {
        if (attacker == null || !attacker.isGame()) return;

        Game game = attacker.getGame();
        boolean cancelled = livingEntity.getHealth() - event.getFinalDamage() <= 0
                ? game.entityDeath(attacker, livingEntity)
                : game.entityDamage(attacker, livingEntity, event.getDamage());
        if (cancelled) event.setCancelled(true);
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
        if (playerData == null || !playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) return;
//        if (!game.getAlive().contains(playerData)) {
//            event.setCancelled(true);
//            return;
//        }

        if (game.playerInteractAtBlock(playerData, block)) event.setCancelled(true);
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
        if (playerData == null || !playerData.isGame()) return;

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

        if (player == null || !player.isGame()) return;

        Game game = player.getGame();
        if (!game.getAlive().contains(player)) {
            event.setCancelled(true);
            return;
        }

        Item item = event.getItem();
        if (game.playerPickupItem(player, item)) event.setCancelled(true);
    }


    @EventHandler
    public void onProjectile(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        ProjectileSource source = projectile.getShooter();
        if (!(source instanceof Player)) return;

        Player player = (Player)source;
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null || !playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.playerLaunchProjectile(playerData, projectile)) event.setCancelled(true);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        ProjectileSource source = projectile.getShooter();
        if (!(source instanceof Player)) return;

        Player player = (Player)source;
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null || !playerData.isGame()) return;

        Game game = playerData.getGame();
        boolean cancelled;

        Block blockHit = event.getHitBlock();
        Entity entityHit = event.getHitEntity();
        if (entityHit != null) cancelled = game.playerHitProjectile(playerData, projectile, entityHit, null);
        else cancelled = game.playerHitProjectile(playerData, projectile,null, blockHit);

        if (cancelled) event.setCancelled(true);
    }

}
