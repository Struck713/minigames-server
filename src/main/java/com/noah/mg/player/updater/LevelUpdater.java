package com.noah.mg.player.updater;

import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import org.bukkit.scheduler.BukkitRunnable;

/** Puts the experience bar back after something has reset the player. */
public class LevelUpdater extends BukkitRunnable {

    private PlayerManager playerManager;

    public LevelUpdater(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @Override
    public void run() {
        for (SlimePlayer player : playerManager.getPlayers()) {
            player.refreshExperienceBar();
        }
    }

}
