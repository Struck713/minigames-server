package com.noah.smg.scoreboard.boards;

import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class LobbyScoreboard extends ScoreboardWrapper {

    public LobbyScoreboard() {
        super("lobby", ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + ServerConstants.SERVER_NAME);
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
        this.addLine("Rank: " + ServerConstants.PRIMARY_COLOR + "Member");
        this.addLine("Name: " + ServerConstants.PRIMARY_COLOR + "Name");
        this.addBlankSpace();
    }

    @Override
    public void update(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        LevelData levelManager = player.getLevels();
        this.setLine(8, this.formatLine("Name", bukkitPlayer.getName()));
        this.setLine(7, this.formatLine("Rank", player.getRank().getName()));
        this.setLine(5, this.formatLine("Coins", "" + player.getCoins()));

        int level = levelManager.getLevel();
        this.setLine(3, this.formatLine("Level", "" + level));
        this.setLine(2, this.formatLine("Exp", "" + LevelData.getTotalExp(level)));
    }
}
