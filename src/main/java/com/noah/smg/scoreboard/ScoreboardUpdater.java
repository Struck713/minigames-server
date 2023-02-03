package com.noah.smg.scoreboard;

import com.noah.smg.game.GameManager;
import com.noah.smg.player.PlayerManager;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;

public class ScoreboardUpdater extends BukkitRunnable {

    private GameManager gameManager;
    private PlayerManager playerManager;

    public ScoreboardUpdater(GameManager gameManager, PlayerManager playerManager) {
        this.gameManager = gameManager;
        this.playerManager = playerManager;
    }

    public void run() {
        this.playerManager.getPlayers().forEach(player -> {
            ScoreboardWrapper wrapper = player.getScoreboardWrapper();
            wrapper.update(player);

            // update all teams on this player instance
            this.playerManager.getPlayers().forEach(wrapper::updateTeam);
        });
    }

    public String formatLine(final String label, final String value) {
        return label + ": " + ChatColor.YELLOW + value;
    }

}
