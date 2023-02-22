package com.noah.mg.game.games.ma;

import com.noah.mg.game.Game;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;

import java.util.Arrays;
import java.util.List;

public class MicroArcadeScoreboard extends GameScoreboard {

    public MicroArcadeScoreboard(MicroArcade game) {
        super(game);
    }

    @Override
    public List<String> init() {
        return Arrays.asList();
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

    }
}
