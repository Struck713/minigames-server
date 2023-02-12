package com.noah.mg.game.games.murder;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.zombie.ZombieSurvival;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;

import java.util.Arrays;
import java.util.List;

public class MurderMysteryScoreboard extends GameScoreboard {

    private MurderMystery murderMystery;
    private PlayerManager playerManager;

    public MurderMysteryScoreboard(MurderMystery murderMystery, PlayerManager playerManager) {
        super(murderMystery);
        this.murderMystery = murderMystery;
        this.playerManager = playerManager;
    }

    @Override
    public List<String> init() {
        return Arrays.asList();
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (this.murderMystery.getState() == Game.State.PRE_STARTED) return;

    }
}

