package com.noah.smg.player.level;

import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.scheduler.BukkitRunnable;

public class LevelUpdater extends BukkitRunnable {

    private PlayerDataManager playerManager;

    public LevelUpdater(PlayerDataManager playerManager) {
        this.playerManager = playerManager;
    }

    @Override
    public void run() {
        for (PlayerData player : playerManager.getConnectedPlayers()) {
            LevelData levelData = player.getLevels();
            levelData.levelUp();
        }
    }
}
