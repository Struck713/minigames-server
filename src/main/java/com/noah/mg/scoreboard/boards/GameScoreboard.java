package com.noah.mg.scoreboard.boards;

import com.noah.mg.game.Game;
import com.noah.mg.scoreboard.ScoreboardType;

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
