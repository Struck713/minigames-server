package com.noah.smg.player.manager.level;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import org.bukkit.scheduler.BukkitRunnable;

public class LevelUpdater extends BukkitRunnable {

    private PlayerManager playerManager;

    public LevelUpdater(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @Override
    public void run() {
        for (ConnectedPlayer player : playerManager.getConnectedPlayers()) {
            LevelManager levelManager = player.getLevelManager();
            levelManager.levelUp();
        }
    }
}
