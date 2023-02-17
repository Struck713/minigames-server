package com.noah.mg.scoreboard.boards;

import com.noah.mg.game.Game;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardType;
import com.noah.mg.scoreboard.ScoreboardWrapper;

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

    @Override
    public void team(ScoreboardWrapper wrapper, PlayerData playerData) {
        // no teams in tab for games
    }

}
