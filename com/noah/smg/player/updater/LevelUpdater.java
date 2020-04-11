package com.noah.smg.player.updater;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.manager.LevelManager;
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
            levelManager.canLevelUp();
        }
    }
}
