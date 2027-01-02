package com.noah.mg.scoreboard;

import com.noah.mg.player.PlayerManager;
import org.bukkit.scheduler.BukkitRunnable;

public class ScoreboardUpdater extends BukkitRunnable {

    private PlayerManager playerManager;

    public ScoreboardUpdater(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    public void run() {
        this.playerManager.getPlayers().forEach(player -> {
            if (player == null) return;

            ScoreboardWrapper wrapper = player.getScoreboardWrapper();
            if (wrapper == null) return;
            wrapper.update(player);

            // update all teams on this player instance
            this.playerManager.getPlayers().forEach(wrapper::updateTeam);
        });
    }

}
