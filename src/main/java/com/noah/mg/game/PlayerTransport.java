package com.noah.mg.game;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.hub.HubItems;
import com.noah.mg.hub.LobbyScoreboard;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Date;
import java.util.stream.Stream;

/** Moves players between the hub and the game lobbies, and decides who can see whom there. */
public class PlayerTransport {

    private final Hub plugin;
    private final PlayerManager playerManager;
    private final LogManager logManager;

    public PlayerTransport(Hub plugin, PlayerManager playerManager, LogManager logManager) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.logManager = logManager;
    }

    public void sendToHub(SlimePlayer player) {
        if (!player.isGame()) {
            player.sendMessage(Lang.wrong("Transport", "You are already in the hub!"));
            return;
        }

        this.leaveGame(player);
        Player bukkitPlayer = player.toBukkit();
        PlayerUtil.reset(bukkitPlayer);
        HubItems.give(bukkitPlayer);

        player.setScoreboard(new LobbyScoreboard());
        player.teleport(ServerConstants.getSpawnLocation());
        this.updateVisibility(player);

        player.sendMessage(Lang.get("Transport", "You returned to the hub."));
    }

    public void sendToPlayer(SlimePlayer player, SlimePlayer target) {
        if (isSameLocation(player, target)) {
            player.sendMessage(Lang.wrong("Transport", "You are already in the same lobby as %s!", target.getName()));
            return;
        }

        player.sendMessage(Lang.get("Transport", "You were sent to %s.", target.getName()));
        if (target.isGame()) {
            this.sendToLobby(player, target.getGame().getLobby());
            return;
        }
        this.sendToHub(player);
    }

    public void sendToLobby(SlimePlayer player, GameLobby lobby) {
        if (isSameLocation(player, lobby.getGame())) {
            player.sendMessage(Lang.wrong("Transport", "You are already in that game lobby."));
            return;
        }

        SlimeRank requiredRank = lobby.getGame().getRequiredRank();
        if (requiredRank.getPower() > player.getRank().getPower()) {
            player.sendMessage(Lang.wrong("Transport", "This lobby requires you to be ranked %s or higher!", requiredRank.getPrefix()));
            return;
        }

        if (player.isGame()) this.leaveGame(player);

        player.setParkour(null); // clear parkour
        player.sendMessage(Lang.get("Transport", "You are being sent to " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
        lobby.join(player);

        this.updateVisibility(player);
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[JOINED: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    private boolean isSameLocation(SlimePlayer player, Game game) { return player.isGame() && player.getGame().equals(game); }
    private boolean isSameLocation(SlimePlayer player, SlimePlayer target) { return !(target.isGame() || player.isGame()) || isSameLocation(player, target.getGame()); }

    private void leaveGame(SlimePlayer player) {
        Game game = player.getGame();
        GameLobby lobby = game.getLobby();

        lobby.leave(player);
        player.sendMessage(Lang.get("Game", "You left " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[LEFT: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    public void updateVisibility(SlimePlayer playerData) {
        Player bukkitPlayer = playerData.toBukkit();
        initialHide(bukkitPlayer);

        Game game = playerData.getGame();
        Stream<SlimePlayer> sharingLocation = game != null
                ? game.getPlayers().stream()
                : this.playerManager.getPlayers().stream().filter(player -> !player.isGame());
        sharingLocation.map(SlimePlayer::toBukkit).forEach(player -> {
            showPlayer(player, bukkitPlayer);
            showPlayer(bukkitPlayer, player);
        });
    }

    private void initialHide(Player player) {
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
