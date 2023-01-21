package com.noah.smg.scoreboard.boards;

import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameLobbyScoreboard extends ScoreboardWrapper {

    private String gameName;
    private int id;

    public GameLobbyScoreboard(String gameName, int id) {
        super("gameLobby", ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + gameName + ChatColor.RESET + " - " + ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + "#" + id);
        this.gameName = gameName;
        this.id = id;
    }

    @Override
    public void init() {
        this.addLine(ServerConstants.PRIMARY_COLOR + "play.smg.com");
        this.addBlankSpace();
        this.addLine("Exp: " + ServerConstants.PRIMARY_COLOR + "0");
        this.addLine("Level: " + ServerConstants.PRIMARY_COLOR + "0");
        this.addBlankSpace();
        this.addLine("Coins: " + ServerConstants.PRIMARY_COLOR + "0");
        this.addBlankSpace();
        this.addLine("Kit: " + ServerConstants.PRIMARY_COLOR + "Kit");
        this.addLine("Map: " + ServerConstants.PRIMARY_COLOR + "None");
        this.addBlankSpace();
        this.addLine("Rank: " + ServerConstants.PRIMARY_COLOR + "Member");
        this.addLine("Name: " + ServerConstants.PRIMARY_COLOR + "Name");
        this.addBlankSpace();
        this.addLine(ChatColor.GRAY + "Waiting for players...");
    }

    @Override
    public void update(PlayerData player) {
        LevelData levelData = player.getLevels();
        Player bukkitPlayer = player.toBukkit();
        this.setLine(11, this.formatLine("Name", bukkitPlayer.getName()));
        this.setLine(10, this.formatLine("Rank", player.getRank().getName()));
        this.setLine(7, this.formatLine("Kit", "None"));
        this.setLine(5, this.formatLine("Coins", "" + player.getCoins()));

        int level = levelData.getLevel();
        this.setLine(3, this.formatLine("Level", "" + level));
        this.setLine(2, this.formatLine("Exp", "" + LevelData.getTotalExp(level)));
    }
}
