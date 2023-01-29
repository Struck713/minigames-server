package com.noah.smg.scoreboard.boards;

import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardType;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class LobbyScoreboard implements ScoreboardType {

    @Override
    public List<String> init() {
        return Arrays.asList(
                ScoreboardWrapper.BLANK,
                this.formatLine("Name", "Loading.."),
                this.formatLine("Rank", "Loading.."),
                ScoreboardWrapper.BLANK,
                this.formatLine("Coins", "Loading.."),
                ScoreboardWrapper.BLANK,
                this.formatLine("Level", "Loading.."),
                this.formatLine("Exp", "Loading.."),
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        LevelData levelManager = player.getLevels();
        wrapper.setLine(9, this.formatLine("Name", bukkitPlayer.getName()));
        wrapper.setLine(8, this.formatLine("Rank", player.getRank().getName()));
        wrapper.setLine(6, this.formatLine("Coins", "" + player.getCoins()));
        wrapper.setLine(4, this.formatLine("Level", "" + levelManager.getLevel()));
        wrapper.setLine(3, this.formatLine("Exp", "" + levelManager.getExp()));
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
