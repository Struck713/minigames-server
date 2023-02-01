package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.kit.KitSelectInventory;
import com.noah.smg.game.map.MapVoteInventory;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemUtil;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GameListener implements Listener {

    private Hub hub;
    private PlayerManager manager;
    private GameHandler handler;

    public GameListener(Hub hub, final PlayerManager manager, final GameHandler handler) {
        this.hub = hub;
        this.manager = manager;
        this.handler = handler;
        hub.registerEvents(this);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location from = event.getFrom();
        Location to = event.getTo();
        PlayerData playerData = this.manager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = this.handler.getLobby(playerData);
        Game game = lobby.getGame();
        Game.State state = game.getState();
        if (state == Game.State.LOBBY) {
            if (to.getY() <= 15) player.teleport(ServerConstants.getGameLobbyLocation());
        } else if (state == Game.State.PRESTARTED) {
            if (to.getWorld() != from.getWorld()) return;
            if (to.getX() != from.getX() || to.getZ() != from.getZ()) event.setCancelled(true);
        } else if (state == Game.State.STARTED) {
            if (to.getY() <= 15) {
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

        final Player damaged = (Player) damagedEntity;
        final Player damager = (Player) damagerEntity;
        final PlayerData damagedPlayerData = this.manager.getByPlayer(damaged);
        final PlayerData damagerPlayerData = this.manager.getByPlayer(damager);
        if (!(damagerPlayerData.getFlag(PlayerData.Flags.GAME) && damagedPlayerData.getFlag(PlayerData.Flags.GAME))) return;

        GameLobby damagedLobby = this.handler.getLobby(damagedPlayerData);
        GameLobby damagerLobby = this.handler.getLobby(damagerPlayerData);
        if (damagedLobby == null || damagerLobby == null) return;
        if (!damagedLobby.equals(damagerLobby)) return;

        Game game = damagedLobby.getGame();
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

        PlayerData playerData = this.manager.getByPlayer((Player) entity);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;
        GameLobby lobby = this.handler.getLobby(playerData);
        if (lobby == null) return;

        Game game = lobby.getGame();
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
    public void onDrop(final PlayerDropItemEvent event) {
        final Player player = event.getPlayer();
        final PlayerData playerData = this.manager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = handler.getLobby(playerData);
        if (lobby == null) return;
        Game game = lobby.getGame();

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
        PlayerData playerData = this.manager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = handler.getLobby(playerData);
        if (lobby == null) return;

        Game game = lobby.getGame();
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
                    KitManager kitManager = game.getKitManager();
                    if (kitManager == null) {
                        player.sendMessage(Lang.get("Kits", "There are no kits for this game."));
                        break;
                    }
                    new KitSelectInventory(this.hub, kitManager, playerData);
                    break;
                case "How To Play":
                    PlayerUtil.clearChat(player);
                    player.sendMessage(
                            Lang.DIVIDER,
                            ChatColor.GREEN.toString() + ChatColor.BOLD + game.getName(),
                            GameItems.from(game.getName()).getDescription(),
                            " ",
                            game.getInformation(),
                            " ",
                            Lang.DIVIDER);
                    break;
            }
            return;
        }

        if (state == Game.State.STARTED) {
            Action action = event.getAction();

            ItemStack hand = event.getItem();
            if (hand != null) {
                boolean cancelled = game.playerInteractWithItem(playerData, hand);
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
        PlayerData playerData = this.manager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = this.handler.getLobby(playerData);
        if (lobby == null) return;
        Game game = lobby.getGame();
        if (game.getState() != Game.State.STARTED) return;

        boolean cancelled = game.playerInteractAtBlock(playerData, block);
        event.setCancelled(cancelled);
    }

//    @EventHandler
//    public void onVehicleMove(VehicleMoveEvent event) {
//        Vehicle vehicle = event.getVehicle();
//        List<Entity> passengers = vehicle.getPassengers();
//        if (passengers.isEmpty()) return;
//
//        for (Entity passenger : passengers) {
//            if (!(passenger instanceof Player)) continue;
//            Player player = (Player) passenger;
//            PlayerData playerData = this.manager.getByPlayer(player);
//            if (!playerData.getFlag(PlayerData.Flags.GAME)) continue;
//
//            GameLobby lobby = this.handler.getLobby(playerData);
//            Game game = lobby.getGame();
//            if (game.getGameState() != GameState.STARTED) continue;
//            if (!game.playerMove(playerData)) continue;
//            vehicle.setVelocity(new Vector(0, 0, 0));
//            break;
//        }
//
//    }

    @EventHandler
    public void onVehicleExit(VehicleExitEvent event) {
        LivingEntity whoExited = event.getExited();
        if (!(whoExited instanceof Player)) return;
        Player player = (Player) whoExited;
        PlayerData playerData = this.manager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = this.handler.getLobby(playerData);
        if (lobby == null) return;

        Game game = lobby.getGame();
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
        System.out.println(event.getPlayer().getName() + ": " + event.getVelocity());
    }

}
