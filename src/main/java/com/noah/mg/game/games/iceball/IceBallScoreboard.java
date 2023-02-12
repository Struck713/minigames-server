package com.noah.mg.game.games.iceball;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;

public class IceBallScoreboard extends GameScoreboard {

    IceBall iceBall;

    public IceBallScoreboard(IceBall iceBall) {
        super(iceBall);
        this.iceBall = iceBall;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                "Shoot the ground with",
                "your snowball cannon to",
                "break the blocks!",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {
        List<PlayerData> players = this.iceBall.getPlayers();
        int i = players.size() + 2;
        for (PlayerData target : players) {
            if (this.iceBall.getAlive().contains(target)) wrapper.setLine(i, ChatColor.WHITE + target.getName());
            else wrapper.setLine(i, ChatColor.GRAY.toString() + ChatColor.ITALIC + target.getName());
            i--;
        }
        wrapper.setBlank(2);
        wrapper.setLine(1, ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL);
    }

}
