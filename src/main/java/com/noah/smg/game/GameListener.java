package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.kit.KitSelectInventory;
import com.noah.smg.game.map.MapVoteInventory;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.util.Lang;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.projectiles.ProjectileSource;

import java.util.List;

public class GameListener implements Listener {

    public enum ClickType {
        LEFT, RIGHT;
    }

    private Hub hub;
    private PlayerManager playerManager;
    private GameManager gameManager;
    private StatisticsManager statisticsManager;

    public GameListener(Hub hub, PlayerManager playerManager, GameManager gameManager, StatisticsManager statisticsManager) {
        this.hub = hub;
        this.playerManager = playerManager;
        this.gameManager = gameManager;
        this.statisticsManager = statisticsManager;
        hub.registerEvents(this);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location from = event.getFrom();
        Location to = event.getTo();

        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        Game.State state = game.getState();
        if (state == Game.State.LOBBY) {
            if (to.getY() <= 15) player.teleport(ServerConstants.getGameLobbyLocation());
        } else if (state == Game.State.PRE_STARTED) {
            if (to.getWorld() != from.getWorld()) return;
            if (to.getX() != from.getX() || to.getZ() != from.getZ()) event.setCancelled(true);
        } else if (state == Game.State.STARTED) {
            if (to.getY() <= 5) {
                game.kill(playerData, "fell into the void.");
                return;
            }
            event.setCancelled(game.playerMove(playerData));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerHit(EntityDamageByEntityEvent event) {
        Entity damagedEntity = event.getEntity();
        Entity damagerEntity = event.getDamager();
        if (!(damagedEntity instanceof Player) || !(damagerEntity instanceof Player)) return;

        Player damaged = (Player) damagedEntity;
        Player damager = (Player) damagerEntity;
        PlayerData damagedPlayerData = this.playerManager.getByPlayer(damaged);
        PlayerData damagerPlayerData = this.playerManager.getByPlayer(damager);
        if (damagedPlayerData == null || damagerPlayerData == null) return;
        if (!(damagedPlayerData.isGame() && damagerPlayerData.isGame())) return;

        Game game = damagedPlayerData.getGame();
        Game damagerGame = damagerPlayerData.getGame();
        if (!game.equals(damagerGame)) return;

        if (game.getState() != Game.State.STARTED) {
            event.setCancelled(true);
            return;
        }

        if (damaged.getHealth() - event.getDamage() <= 0) {
            game.playerDeath(damagedPlayerData, damagerPlayerData);
            game.kill(damagedPlayerData, "died by the hand of " + ChatColor.WHITE + damager.getName() + ChatColor.GRAY + ".");
            event.setCancelled(true);
            return;
        }

        boolean cancelled = game.playerDamage(damagedPlayerData, damagerPlayerData);
        event.setCancelled(cancelled);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) return;

        PlayerData playerData = this.playerManager.getByPlayer((Player) entity);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) {
            event.setCancelled(true);
            return;
        }

        Player player = playerData.toBukkit();
        if (player.getHealth() - event.getDamage() <= 0) {
            game.playerDeath(playerData, null);
            game.kill(playerData, "died.");
            event.setCancelled(true);
            return;
        }

        EntityDamageEvent.DamageCause cause = event.getCause();
        if (cause == EntityDamageEvent.DamageCause.CONTACT || cause == EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;

        boolean cancelled = game.playerDamage(playerData);
        event.setCancelled(cancelled);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() == Game.State.STARTED) {
            event.setCancelled(!game.isCanDropItems());
            return;
        }

        event.setCancelled(!playerData.getFlag(PlayerData.Flags.EDIT));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        GameLobby lobby = game.getLobby();
        Game.State state = game.getState();
        if (state == Game.State.LOBBY) {
            event.setCancelled(true);

            ItemStack clicked = player.getInventory().getItemInMainHand();
            String name = ItemUtil.getName(clicked);
            if (name == null) return;
            switch (name) {
                case "Vote":
                    MapVoteInventory inventory = lobby.getMapManager().getMapVoteInventory();
                    inventory.openInventory(player);
                    break;
                case "Kits":
                    if (!game.hasKitManager()) {
                        player.sendMessage(Lang.get("Kits", "There are no kits for this game."));
                        break;
                    }
                    KitManager kitManager = game.getKitManager();
                    new KitSelectInventory(this.hub, game, kitManager, this.statisticsManager, playerData);
                    break;
                case "How To Play": game.showInformation(playerData); break;
            }
            return;
        }

        if (state == Game.State.STARTED) {
            Action action = event.getAction();

            ItemStack hand = event.getItem();
            if (hand != null) {
                ClickType type = ClickType.LEFT;
                if (action == Action.RIGHT_CLICK_BLOCK || action == Action.RIGHT_CLICK_AIR) type = ClickType.RIGHT;
                boolean cancelled = game.playerInteractWithItem(playerData, type, hand);
                event.setCancelled(cancelled);
            }

            if (action == Action.RIGHT_CLICK_BLOCK || action == Action.LEFT_CLICK_BLOCK) {
                Block block = event.getClickedBlock();
                if (block == null) return;

                boolean cancelled = game.playerInteractAtBlock(playerData, block);
                event.setCancelled(cancelled);
            }
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        event.setCancelled(!playerData.getFlag(PlayerData.Flags.EDIT));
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
        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        if (game.getState() != Game.State.STARTED) return;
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
        PlayerData playerData = this.playerManager.getByPlayer(player);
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
    public void onProjectile(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        ProjectileSource source = projectile.getShooter();
        if (!(source instanceof Player)) return;

        Player player = (Player)source;
        PlayerData playerData = this.playerManager.getByPlayer(player);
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
        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        boolean cancelled;

        Block blockHit = event.getHitBlock();
        Entity entityHit = event.getHitEntity();
        if (entityHit != null) cancelled = game.playerHitProjectile(playerData, projectile, entityHit, null);
        else cancelled = game.playerHitProjectile(playerData, projectile,null, blockHit);

        event.setCancelled(cancelled);
    }

    @EventHandler
    public void onVehicleExit(VehicleExitEvent event) {
        LivingEntity whoExited = event.getExited();
        if (!(whoExited instanceof Player)) return;
        Player player = (Player) whoExited;
        PlayerData playerData = this.playerManager.getByPlayer(player);
        if (!playerData.isGame()) return;

        Game game = playerData.getGame();
        boolean cancelled = game.vehicleExit(playerData);
        event.setCancelled(cancelled);
    }

    @EventHandler
    public void onVehicleDamage(VehicleDestroyEvent event) {
        Vehicle entity = event.getVehicle();
        if (!(entity instanceof Boat)) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onVelocity(PlayerVelocityEvent event) {
        // System.out.println(event.getPlayer().getName() + ": " + event.getVelocity());
    }

}
