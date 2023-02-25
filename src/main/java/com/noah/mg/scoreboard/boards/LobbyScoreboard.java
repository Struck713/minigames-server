package com.noah.mg.scoreboard.boards;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.SlimeLevel;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardType;
import com.noah.mg.scoreboard.ScoreboardWrapper;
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
                this.formatLine("Crates", "Loading.."),
                ScoreboardWrapper.BLANK,
                this.formatLine("Level", "Loading.."),
                this.formatLine("Exp", "Loading.."),
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, SlimePlayer player) {
        Player bukkitPlayer = player.toBukkit();
        SlimeLevel levelManager = player.getLevels();

        int level = levelManager.getLevel();
        int exp = SlimeLevel.getTotalExp(level) + levelManager.getExp();

        wrapper.setLine(10, this.formatLine("Name", bukkitPlayer.getName()));
        wrapper.setLine(9, this.formatLine("Rank", player.getRank().getName()));
        wrapper.setLine(7, this.formatLine("Coins", player.getCoins()));
        wrapper.setLine(6, this.formatLine("Crates", player.getCrates()));
        wrapper.setLine(4, this.formatLine("Level", levelManager.getLevel()));
        wrapper.setLine(3, this.formatLine("Exp", levelManager.toString()));
    }

    @Override
    public String getTitle() {
        return ServerConstants.SERVER_NAME;
    }

    @Override
    public String getName() {
        return "lobby";
    }
}
