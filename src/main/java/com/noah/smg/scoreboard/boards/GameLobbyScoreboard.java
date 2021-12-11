package com.noah.smg.scoreboard.boards;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.level.LevelManager;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameLobbyScoreboard extends ScoreboardWrapper {

    private String gameName;
    private int id;

    public GameLobbyScoreboard(String gameName, int id) {
        super("gameLobby", ChatColor.YELLOW + ChatColor.BOLD.toString() + gameName + ChatColor.RESET + " - " + ChatColor.YELLOW + ChatColor.BOLD.toString() + "#" + id);
        this.gameName = gameName;
        this.id = id;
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
        this.addLine("Kit: " + ChatColor.YELLOW + "Kit");
        this.addLine("Map: " + ChatColor.YELLOW + "None");
        this.addBlankSpace();
        this.addLine("Rank: " + ChatColor.YELLOW + "Member");
        this.addLine("Name: " + ChatColor.YELLOW + "Name");
        this.addBlankSpace();
        this.addLine(ChatColor.GRAY + "Waiting for players...");
    }

    @Override
    public void update(ConnectedPlayer player) {
        LevelManager levelManager = player.getLevelManager();
        Player bukkitPlayer = player.getPlayer();
        this.setLine(11, this.formatLine("Name", bukkitPlayer.getName()));
        this.setLine(10, this.formatLine("Rank", player.getRank().getName()));
        this.setLine(7, this.formatLine("Kit", "None"));
        this.setLine(5, this.formatLine("Coins", "" + player.getCoins()));

        int level = levelManager.getLevel();
        this.setLine(3, this.formatLine("Level", "" + level));
        this.setLine(2, this.formatLine("Exp", "" + LevelManager.getTotalExp(level)));
    }
}
