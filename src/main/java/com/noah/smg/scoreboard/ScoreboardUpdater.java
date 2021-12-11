package com.noah.smg.scoreboard;

import com.noah.smg.game.GameHandler;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;

public class ScoreboardUpdater extends BukkitRunnable {

    private GameHandler gameHandler;
    private PlayerManager playerManager;

    public ScoreboardUpdater(GameHandler gameHandler, PlayerManager playerManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
    }

    public void run() {
        for (final ConnectedPlayer player : this.playerManager.getConnectedPlayers()) {
            player.getScoreboardWrapper().update(player);
        }
    }

    public String formatLine(final String label, final String value) {
        return label + ": " + ChatColor.YELLOW + value;
    }

}
