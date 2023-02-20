package com.noah.mg.player.updater;

import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.LevelData;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.SoundUtil;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class LevelUpdater extends BukkitRunnable {

    private PlayerManager playerManager;

    public LevelUpdater(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @Override
    public void run() {
        for (PlayerData player : playerManager.getPlayers()) {
            this.levelUp(player);
        }
    }

    public void levelUp(PlayerData playerData) {
        LevelData levels = playerData.getLevels();
        if (levels.getLevel() <= -1) {
            return;
        }

        int exp = levels.getExp();
        int level = levels.getLevel();

        while (exp >= LevelData.getExp(level)) {
            exp = (int) (exp - LevelData.getExp(level));
            level++;
        }
        if (level > 100) {
            level = 100;
        }

        Player bukkitPlayer = playerData.toBukkit();
        if (level > levels.getLevel() && level != 0) {
            bukkitPlayer.sendMessage(Lang.DIVIDER);
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(ChatColor.GREEN + ChatColor.BOLD.toString() + "Level up!");
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(ChatColor.GRAY + "You are now " + ChatColor.WHITE + "Level " + level + ChatColor.GRAY + "!");
            bukkitPlayer.sendMessage(ChatColor.GRAY + "You need " + ChatColor.WHITE + LevelData.getExp(level) + " exp" + ChatColor.GRAY + " to get to the next level.");
            bukkitPlayer.sendMessage(" ");
            bukkitPlayer.sendMessage(Lang.DIVIDER);
            SoundUtil.send(bukkitPlayer, Sound.ENTITY_PLAYER_LEVELUP);

            levels.setExp(levels.getExp() - levels.getExpNeeded());
        }

        levels.setLevel(level);
        bukkitPlayer.setExp((float) (1.0D * exp / LevelData.getExp(level)));
        bukkitPlayer.setLevel(level);
    }

}
