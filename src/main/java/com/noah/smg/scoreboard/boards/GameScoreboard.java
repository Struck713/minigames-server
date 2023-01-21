package com.noah.smg.scoreboard.boards;

import com.noah.smg.game.Game;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;

// wrap scoreboard code for games
public abstract class GameScoreboard extends ScoreboardWrapper {

    private Game game;

    public GameScoreboard(Game game) {
        super(game.getName(), ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + game.getName());
    }

}
