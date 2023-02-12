package com.noah.mg.game.games.zombie;

import com.noah.mg.game.Game;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;

import java.util.Arrays;
import java.util.List;

public class ZombieSurvivalScoreboard extends GameScoreboard {

    private ZombieSurvival zombieSurvival;
    private PlayerManager playerManager;

    public ZombieSurvivalScoreboard(ZombieSurvival zombieSurvival, PlayerManager playerManager) {
        super(zombieSurvival);
        this.zombieSurvival = zombieSurvival;
        this.playerManager = playerManager;
    }

    @Override
    public List<String> init() {
        return Arrays.asList();
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (this.zombieSurvival.getState() == Game.State.PRE_STARTED) return;

    }
}

