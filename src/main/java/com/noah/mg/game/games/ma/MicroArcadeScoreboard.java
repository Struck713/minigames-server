package com.noah.mg.game.games.ma;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;

public class MicroArcadeScoreboard extends GameScoreboard {

    public MicroArcadeScoreboard(MicroArcade game) {
        super(game);
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                "Up next: " + ChatColor.AQUA + "Loading..",
                ScoreboardWrapper.BLANK,
                "You have " + ServerConstants.PRIMARY_COLOR + "0" + ChatColor.WHITE + " points.",
                "You are in " + ServerConstants.PRIMARY_COLOR + "last place" + ChatColor.WHITE + ".",
                ScoreboardWrapper.BLANK,
                "Current leaderboard:",
                ChatColor.YELLOW + "#1 " + ChatColor.WHITE + "None",
                ChatColor.GRAY + "#2 " + ChatColor.WHITE + "None",
                ChatColor.GOLD + "#3 " + ChatColor.WHITE + "None",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

    }
}
