package com.noah.mg.game.games.hg;

import java.util.List;

import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;

public class HungerGamesScoreboard extends GameScoreboard {

    private HungerGames hungerGames;

    public HungerGamesScoreboard(HungerGames hungerGames) {
        super(hungerGames);
        this.hungerGames = hungerGames;
    }

    @Override
    public List<String> init() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'init'");
    }

    @Override
    public void update(ScoreboardWrapper wrapper, SlimePlayer player) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }
    
}
