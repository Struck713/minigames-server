package com.noah.mg.game;

import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardType;
import com.noah.mg.scoreboard.ScoreboardWrapper;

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

    private static final String PLAYERS = "Players";

    @Override
    public void team(ScoreboardWrapper wrapper, SlimePlayer playerData) {
        wrapper.joinTeam(PLAYERS, playerData.getName(), team -> { });
    }

}
