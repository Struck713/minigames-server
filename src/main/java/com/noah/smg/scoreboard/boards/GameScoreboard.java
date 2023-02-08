package com.noah.smg.scoreboard.boards;

import com.noah.smg.game.Game;
import com.noah.smg.scoreboard.ScoreboardType;

// wrap scoreboard code for games
public abstract class GameScoreboard implements ScoreboardType {

    private Game game;

    public GameScoreboard(Game game) {
        this.game = game;
    }

    @Override
    public String getTitle() {
        return game.getName();
    }

    @Override
    public String getName() {
        return game.getName();
    }
}
