package com.noah.smg.game;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class GameListener implements Listener {
    private PlayerManager manager;
    private GameHandler handler;

    public GameListener(final PlayerManager manager, final GameHandler handler) {
        this.manager = manager;
        this.handler = handler;
    }

    @EventHandler
    public void onMove(final PlayerMoveEvent event) {
        final Player player = event.getPlayer();
        final ConnectedPlayer connectedPlayer = this.manager.getByPlayer(player);
        if (connectedPlayer.isGame()) {
            final GameLobby lobby = this.handler.getLobby(connectedPlayer);
            final GameState gameState = lobby.getGame().getGameState();
            if (gameState == GameState.PRESTARTED) {
                final Location from = event.getFrom();
                final Location to = event.getTo();
                if (to.getWorld() != from.getWorld()) {
                    return;
                }
                if (to.getX() != from.getX() || to.getZ() != from.getZ()) {
                    player.teleport(from);
                }
            } else if (gameState == GameState.STARTED) {
                return;
            }
        }
    }

    @EventHandler
    public void onPlayerHit(final EntityDamageByEntityEvent event) {
        final Entity e1 = event.getEntity();
        final Entity d1 = event.getDamager();
        if (!(e1 instanceof Player) || !(d1 instanceof Player)) {
            return;
        }
        final Player player = (Player) e1;
        final Player damager = (Player) d1;
        final ConnectedPlayer connectedPlayer = this.manager.getByPlayer(player);
        final ConnectedPlayer connectedPlayer2 = this.manager.getByPlayer(player);
        if (connectedPlayer.isGame() && connectedPlayer2.isGame()) {
            final GameLobby lobby = this.handler.getLobby(connectedPlayer);
            final GameState gameState = lobby.getGame().getGameState();
            if (gameState == GameState.STARTED) {
                event.setCancelled(false);
                final boolean cancelled = lobby.getGame().playerHitPlayer(player, damager);
                event.setCancelled(cancelled);
                return;
            }
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(final PlayerDropItemEvent event) {
        final Player player = event.getPlayer();
        final ConnectedPlayer connectedPlayer = this.manager.getByPlayer(player);
        if (connectedPlayer.isGame()) {
            final GameLobby lobby = this.handler.getLobby(connectedPlayer);
            final GameState gameState = lobby.getGame().getGameState();
            if (gameState == GameState.PRESTARTED || gameState == GameState.STARTED) {
                event.setCancelled(true);
            }
        }
    }
}
