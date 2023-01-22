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
        this.playerManager.getConnectedPlayers().forEach(player -> {
            ScoreboardWrapper wrapper = player.getScoreboardWrapper();
            wrapper.update(player);

            // update all teams on this player instance
            this.playerManager.getConnectedPlayers().forEach(wrapper::updateTeam);
        });
    }

    public String formatLine(final String label, final String value) {
        return label + ": " + ChatColor.YELLOW + value;
    }

}
