package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.kit.KitSelectInventory;
import com.noah.smg.game.map.MapVoteInventory;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.ItemStack;

public class GameListener implements Listener {

    private Hub hub;
    private PlayerDataManager manager;
    private GameHandler handler;

    public GameListener(Hub hub, final PlayerDataManager manager, final GameHandler handler) {
        this.hub = hub;
        this.manager = manager;
        this.handler = handler;
        hub.registerEvents(this);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = this.manager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = this.handler.getLobby(playerData);
        Game game = lobby.getGame();
        GameState gameState = game.getGameState();
        if (gameState == GameState.LOBBY) {
            if (player.getLocation().getY() >= 15) return;
            player.teleport(ServerConstants.getGameLobbyLocation());
        } else if (gameState == GameState.PRESTARTED) {
            Location from = event.getFrom();
            Location to = event.getTo();
            if (to.getWorld() != from.getWorld()) return;
            if (to.getX() != from.getX() || to.getZ() != from.getZ()) player.teleport(from);
        } else if (gameState == GameState.STARTED) game.playerMove(playerData);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerHit(final EntityDamageByEntityEvent event) {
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
        if (damagedLobby.equals(damagerLobby)) return;

        Game game = damagedLobby.getGame();
        GameState gameState = game.getGameState();
        if (gameState == GameState.STARTED) {
            if (damaged.getHealth() - event.getDamage() <= 0) {
                game.playerDeath(damagedPlayerData, damagerPlayerData);
                game.kill(damagedPlayerData, "died by the hand of " + ChatColor.WHITE + damager.getName() + ChatColor.GRAY + ".");
                event.setCancelled(true);
            }

            boolean cancelled = game.playerHitPlayer(damagedPlayerData, damagerPlayerData);
            event.setCancelled(cancelled);
        }
    }

    @EventHandler
    public void onDeath(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) return;
        PlayerData playerData = this.manager.getByPlayer((Player) entity);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = this.handler.getLobby(playerData);
        if (lobby == null) return;

        Game game = lobby.getGame();
        if (game.getGameState() != GameState.STARTED) return;

        Player player = playerData.toBukkit();
        if (player.getHealth() - event.getDamage() <= 0) {
            game.playerDeath(playerData, null);
            game.kill(playerData, "died.");
        }

    }

    @EventHandler
    public void onDrop(final PlayerDropItemEvent event) {
        final Player player = event.getPlayer();
        final PlayerData playerData = this.manager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = this.handler.getLobby(playerData);
        Game game = lobby.getGame();
        GameState gameState = game.getGameState();
        if (gameState == GameState.PRESTARTED || gameState == GameState.STARTED) event.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = this.manager.getByPlayer(player);
        if (!playerData.getFlag(PlayerData.Flags.GAME)) return;

        GameLobby lobby = handler.getLobby(playerData);
        if (lobby == null) return;

        Game game = lobby.getGame();
        GameState gameState = game.getGameState();
        if (gameState == GameState.LOBBY) {
            event.setCancelled(true);
            ItemStack clicked = player.getInventory().getItemInMainHand();
            if (clicked == null) return;
            if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return;

            String name = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
            if (name.equalsIgnoreCase("Vote")) {
                MapVoteInventory inventory = lobby.getMapManager().getMapVoteInventory();
                inventory.openInventory(player);
                return;
            }
            if (name.equalsIgnoreCase("Kits")) {
                KitManager kitManager = game.getKitManager();
                if (kitManager == null) {
                    player.sendMessage(Lang.get("Kits", "There are no kits for this game."));
                    return;
                }
                new KitSelectInventory(this.hub, kitManager, playerData);
                return;
            }
            return;
        }

        if (gameState == GameState.STARTED) {
            Action action = event.getAction();
            if (!(action == Action.RIGHT_CLICK_BLOCK || action == Action.LEFT_CLICK_BLOCK)) return;

            Block block = event.getClickedBlock();
            if (block == null) return;

            boolean cancelled = lobby.getGame().playerInteractAtBlock(playerData, block);
            event.setCancelled(cancelled);
            return;
        }

        event.setCancelled(true);
    }


    @EventHandler
    public void onVehicleDamage(VehicleDamageEvent event) {
        Entity entity = event.getVehicle();
        if (!(entity instanceof Boat)) return;
        event.setDamage(0);
        event.setCancelled(true);
    }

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

}
