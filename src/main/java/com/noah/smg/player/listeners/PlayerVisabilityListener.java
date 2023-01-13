package com.noah.smg.player.listeners;

import com.noah.smg.game.GameHandler;
import com.noah.smg.player.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerVisabilityListener implements Listener {

    private JavaPlugin plugin;
    private GameHandler gameHandler;
    private PlayerDataManager playerManager;

    public PlayerVisabilityListener(JavaPlugin plugin, GameHandler gameHandler, PlayerDataManager playerManager) {
        this.plugin = plugin;
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
//        Player player = event.getPlayer();
//        ConnectedPlayer connectedPlayer = playerManager.getByPlayer(player);
//
//        hideForAll(player);
//
//        if (connectedPlayer.isGame()) {
//            GameLobby lobby = gameHandler.getLobby(connectedPlayer);
//            if (lobby == null) {
//                return;
//            }
//            new BukkitRunnable() {
//                @Override
//                public void run() {
//                    for (ConnectedPlayer players : lobby.getGame().getPlayers()) {
//                        showPlayer(players.getPlayer(), player);
//                    }
//                }
//            }.runTaskLater(plugin, 2l);
//            return;
//        }
//
//        showForWorld(player, player.getWorld());

    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
//        Player player = event.getPlayer();
//        hideForAll(player);
//
//        new BukkitRunnable() {
//            @Override
//            public void run() {
//                showForWorld(player, player.getWorld());
//            }
//        }.runTaskLater(plugin, 2l);

    }

    public void hideForAll(Player player) {
        for (Player players : Bukkit.getOnlinePlayers()) {
            hideForPlayer(players, player);
        }
    }

    public void showForAll(Player player) {
        for (Player players : Bukkit.getOnlinePlayers()) {
            showPlayer(players, player);
        }
    }

    public void hideForWorld(Player player, World world) {
        for (Player players : world.getPlayers()) {
            hideForPlayer(players, player);
        }
    }

    public void showForWorld(Player player, World world) {
        for (Player players : world.getPlayers()) {
            showPlayer(players, player);
        }
    }

    public void showPlayer(Player player, Player player1) {
        player.showPlayer(plugin, player1);
    }

    public void hideForPlayer(Player player, Player player1) {
        player.hidePlayer(plugin, player1);
    }

    public boolean canSee(Player player, Player player1) {
        return player.canSee(player1);
    }



}
