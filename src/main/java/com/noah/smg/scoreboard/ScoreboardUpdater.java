package com.noah.smg.scoreboard;

import com.noah.smg.game.GameHandler;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Team;

public class ScoreboardUpdater extends BukkitRunnable {

    private GameHandler gameHandler;
    private PlayerDataManager playerManager;

    public ScoreboardUpdater(GameHandler gameHandler, PlayerDataManager playerManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
    }

    public void run() {
        for (final PlayerData player : this.playerManager.getConnectedPlayers()) {
            ScoreboardWrapper wrapper = player.getScoreboardWrapper();
            wrapper.update(player);
            wrapper.teamRegister();
            wrapper.teamUpdate(player);
        }

    }

    public String formatLine(final String label, final String value) {
        return label + ": " + ChatColor.YELLOW + value;
    }

}
