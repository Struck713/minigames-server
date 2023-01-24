package com.noah.smg.player;

import com.noah.smg.game.Game;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class PlayerVisibilityManager {

    private JavaPlugin plugin;
    private GameHandler gameHandler;
    private PlayerDataManager playerManager;

    public PlayerVisibilityManager(JavaPlugin plugin, GameHandler gameHandler, PlayerDataManager playerManager) {
        this.plugin = plugin;
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
    }

    public void update(PlayerData playerData) {
        Player bukkitPlayer = playerData.toBukkit();
        initialHide(bukkitPlayer);

        GameLobby lobby = this.gameHandler.getLobby(playerData);
        if (lobby == null) {
            this.gameHandler.getLobbies()
                    .stream()
                    .map(GameLobby::getGame)
                    .map(Game::getPlayers)
                    .flatMap(List::stream)
                    .map(PlayerData::toBukkit)
                    .forEach(player -> {
                        showPlayer(player, bukkitPlayer);
                        showPlayer(bukkitPlayer, player);
                    });
            return;
        }

        lobby.getGame().getPlayers()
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
