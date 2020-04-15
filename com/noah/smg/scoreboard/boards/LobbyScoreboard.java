package com.noah.smg.scoreboard.boards;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.level.LevelManager;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class LobbyScoreboard extends ScoreboardWrapper {

    public LobbyScoreboard() {
        super("lobby", ChatColor.YELLOW + ChatColor.BOLD.toString() + "Struck's Minigames");
    }

    @Override
    public void init() {
        this.addLine(ChatColor.YELLOW + "play.smg.com");
        this.addBlankSpace();
        this.addLine("Exp: " + ChatColor.YELLOW + "0");
        this.addLine("Level: " + ChatColor.YELLOW + "0");
        this.addBlankSpace();
        this.addLine("Coins: " + ChatColor.YELLOW + "0");
        this.addBlankSpace();
        this.addLine("Rank: " + ChatColor.YELLOW + "Member");
        this.addLine("Name: " + ChatColor.YELLOW + "Name");
        this.addBlankSpace();
    }

    @Override
    public void update(ConnectedPlayer player) {
        Player bukkitPlayer = player.getPlayer();
        LevelManager levelManager = player.getLevelManager();
        this.setLine(8, this.formatLine("Name", bukkitPlayer.getName()));
        this.setLine(7, this.formatLine("Rank", player.getRank().getName()));
        this.setLine(5, this.formatLine("Coins", "" + player.getCoins()));

        int level = levelManager.getLevel();
        this.setLine(3, this.formatLine("Level", "" + level));
        this.setLine(2, this.formatLine("Exp", "" + LevelManager.getTotalExp(level)));
    }
}
