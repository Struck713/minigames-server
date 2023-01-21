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
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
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
    public void onMove(final PlayerMoveEvent event) {
        final Player player = event.getPlayer();
        final PlayerData connectedPlayer = this.manager.getByPlayer(player);
        if (connectedPlayer.getFlag(PlayerData.Flags.GAME)) {
            final GameLobby lobby = this.handler.getLobby(connectedPlayer);
            final GameState gameState = lobby.getGame().getGameState();
            if (gameState == GameState.LOBBY) {
                if (player.getLocation().getY() <= 15) player.teleport(ServerConstants.getGameLobbyLocation());
            } else if (gameState == GameState.PRESTARTED) {
                final Location from = event.getFrom();
                final Location to = event.getTo();
                if (to.getWorld() != from.getWorld()) {
                    return;
                }
                if (to.getX() != from.getX() || to.getZ() != from.getZ()) {
                    player.teleport(from);
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerHit(final EntityDamageByEntityEvent event) {
        final Entity e1 = event.getEntity();
        final Entity d1 = event.getDamager();
        if (!(e1 instanceof Player) || !(d1 instanceof Player)) return;
        final Player player = (Player) e1;
        final Player damager = (Player) d1;
        final PlayerData connectedPlayer = this.manager.getByPlayer(player);
        final PlayerData connectedPlayer2 = this.manager.getByPlayer(damager);
        final GameLobby lobby = this.handler.getLobby(connectedPlayer);
        if (lobby == null) return;
        final GameLobby lobby2 = this.handler.getLobby(connectedPlayer2);
        if (lobby2 == null) return;
        if (lobby.equals(lobby2)) {
            final GameState gameState = lobby.getGame().getGameState();
            if (gameState == GameState.STARTED) {
                if (player.getHealth() - event.getDamage() <= 0) {
                    lobby.getGame().playerDeath(connectedPlayer, connectedPlayer2);
                    lobby.getGame().kill(connectedPlayer, "died by the hand of " + ChatColor.WHITE + damager.getName() + ChatColor.GRAY + ".");
                    event.setCancelled(true);
                    return;
                }
                boolean cancelled = lobby.getGame().playerHitPlayer(connectedPlayer, connectedPlayer2);
                event.setCancelled(cancelled);
                return;
            }
            event.setCancelled(true);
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
        final PlayerData connectedPlayer = this.manager.getByPlayer(player);
        if (connectedPlayer.getFlag(PlayerData.Flags.GAME)) {
            final GameLobby lobby = this.handler.getLobby(connectedPlayer);
            final GameState gameState = lobby.getGame().getGameState();
            if (gameState == GameState.PRESTARTED || gameState == GameState.STARTED) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        PlayerData connectedPlayer = this.manager.getByPlayer(player);
        if (connectedPlayer.getFlag(PlayerData.Flags.GAME)) {
            GameLobby lobby = handler.getLobby(connectedPlayer);
            if (lobby == null) return;

            GameState gameState = lobby.getGame().getGameState();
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
                    KitManager kitManager = lobby.getGame().getKitManager();
                    if (kitManager == null) {
                        player.sendMessage(Lang.get("Kits", "There are no kits for this game."));
                        return;
                    }
                    new KitSelectInventory(hub, kitManager, connectedPlayer);
                    return;
                }
                return;
            }

            if (gameState == GameState.STARTED) {
                Action action = event.getAction();
                if (action == Action.RIGHT_CLICK_BLOCK || action == Action.LEFT_CLICK_BLOCK) {
                    Block block = event.getClickedBlock();
                    if (block == null) {
                        return;
                    }
                    boolean cancelled = lobby.getGame().playerInteractAtBlock(player, block);
                    event.setCancelled(cancelled);
                }
                return;
            }
            event.setCancelled(true);
        }
    }


}
