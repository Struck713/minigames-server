package com.noah.smg.game.games.iceball;

import com.noah.smg.game.Game;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameScoreboard;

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
        return Arrays.asList("");
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

    }

}
