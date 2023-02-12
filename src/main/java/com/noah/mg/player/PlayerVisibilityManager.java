package com.noah.mg.player;

import com.noah.mg.Hub;
import com.noah.mg.game.Game;
import com.noah.mg.listeners.events.PlayerDataEvent;
import com.noah.mg.player.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class PlayerVisibilityManager implements Listener {

    private Hub plugin;
    private PlayerManager playerManager;

    public PlayerVisibilityManager(Hub plugin, PlayerManager playerManager) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        plugin.registerEvents(this);
    }

    @EventHandler
    public void onPlayerDataEvent(PlayerDataEvent event) {
        this.update(event.getPlayerData());
    }

    public void update(PlayerData playerData) {
        Player bukkitPlayer = playerData.toBukkit();
        initialHide(bukkitPlayer);

        Game game = playerData.getGame();
        if (game == null) {
            this.playerManager.getPlayers()
                    .stream()
                    .filter(player -> !player.isGame())
                    .map(PlayerData::toBukkit)
                    .forEach(player -> {
                        showPlayer(player, bukkitPlayer);
                        showPlayer(bukkitPlayer, player);
                    });
            return;
        }

        game.getPlayers()
                .stream()
                .map(PlayerData::toBukkit)
                .forEach(player -> {
                    showPlayer(player, bukkitPlayer);
                    showPlayer(bukkitPlayer, player);
                });
    }

    public void initialHide(Player player) {
        Bukkit.getOnlinePlayers().forEach(toHide -> {
            hidePlayer(player, toHide);
            hidePlayer(toHide, player);
        });
    }

    private void showPlayer(Player player, Player toShow) {
        if (player.equals(toShow)) return;
        if (player.canSee(toShow)) return;
        player.showPlayer(this.plugin, toShow);
    }

    private void hidePlayer(Player player, Player toHide) {
        if (player.equals(toHide)) return;
        if (!player.canSee(toHide)) return;
        player.hidePlayer(this.plugin, toHide);
    }

}
