package com.noah.smg.scoreboard;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ScoreboardUpdater extends BukkitRunnable {
    private PlayerManager playerManager;

    public ScoreboardUpdater(final PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    public void run() {
        for (final ConnectedPlayer player : this.playerManager.getConnectedPlayers()) {
            final Player bukkitPlayer = player.getPlayer();
            final ScoreboardWrapper wrapper = player.getScoreboardWrapper();
            if (!player.isGame()) {
                wrapper.setLine(8, this.formatLine("Name", bukkitPlayer.getName()));
                wrapper.setLine(7, this.formatLine("Rank", player.getRank().getName()));
                wrapper.setLine(5, this.formatLine("Coins", "" + player.getCoins()));
                wrapper.setLine(3, this.formatLine("Level", "0"));
                wrapper.setLine(2, this.formatLine("Exp", "0"));
            } else {
                wrapper.setLine(11, this.formatLine("Name", bukkitPlayer.getName()));
                wrapper.setLine(10, this.formatLine("Rank", player.getRank().getName()));
                wrapper.setLine(7, this.formatLine("Kit", "None"));
                wrapper.setLine(5, this.formatLine("Coins", "" + player.getCoins()));
                wrapper.setLine(3, this.formatLine("Level", "0"));
                wrapper.setLine(2, this.formatLine("Exp", "0"));
            }
        }
    }

    public String formatLine(final String label, final String value) {
        return label + ": " + ChatColor.YELLOW + value;
    }
}
