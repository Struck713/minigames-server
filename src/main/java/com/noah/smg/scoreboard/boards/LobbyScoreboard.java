package com.noah.smg.scoreboard.boards;

import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardType;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class LobbyScoreboard implements ScoreboardType {

    @Override
    public void init(ScoreboardWrapper wrapper) {
        wrapper.addLine(ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL);
        wrapper.addBlankSpace();
        wrapper.addLine(this.formatLine("Exp", "Loading.."));
        wrapper.addLine(this.formatLine("Level", "Loading.."));
        wrapper.addBlankSpace();
        wrapper.addLine(this.formatLine("Coins", "Loading.."));
        wrapper.addBlankSpace();
        wrapper.addLine(this.formatLine("Rank", "Loading.."));
        wrapper.addLine(this.formatLine("Name", "Loading.."));
        wrapper.addBlankSpace();
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        LevelData levelManager = player.getLevels();
        wrapper.setLine(8, this.formatLine("Name", bukkitPlayer.getName()));
        wrapper.setLine(7, this.formatLine("Rank", player.getRank().getName()));
        wrapper.setLine(5, this.formatLine("Coins", "" + player.getCoins()));
        wrapper.setLine(3, this.formatLine("Level", "" + levelManager.getLevel()));
        wrapper.setLine(2, this.formatLine("Exp", "" + levelManager.getExp()));
    }

    @Override
    public String getTitle() {
        return ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + ServerConstants.SERVER_NAME;
    }

    @Override
    public String getName() {
        return "lobby";
    }
}
