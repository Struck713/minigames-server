package com.noah.smg.scoreboard.boards;

import com.noah.smg.game.Game;
import com.noah.smg.scoreboard.ScoreboardType;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;

// wrap scoreboard code for games
public abstract class GameScoreboard implements ScoreboardType {

    private Game game;

    public GameScoreboard(Game game) {
        this.game = game;
    }

    @Override
    public String getTitle() {
        return ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + game.getName();
    }

    @Override
    public String getName() {
        return game.getName();
    }
}
