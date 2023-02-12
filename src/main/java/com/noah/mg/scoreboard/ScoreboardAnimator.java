package com.noah.mg.scoreboard;

import com.noah.mg.game.GameManager;
import com.noah.mg.player.PlayerManager;
import org.bukkit.scheduler.BukkitRunnable;

public class ScoreboardAnimator extends BukkitRunnable {

    private GameManager gameManager;
    private PlayerManager playerManager;

    public ScoreboardAnimator(GameManager gameManager, PlayerManager playerManager) {
        this.gameManager = gameManager;
        this.playerManager = playerManager;
    }

    public void run() {
        this.playerManager.getPlayers().forEach(player -> {
            ScoreboardWrapper wrapper = player.getScoreboardWrapper();
            wrapper.animate();
        });
    }

}