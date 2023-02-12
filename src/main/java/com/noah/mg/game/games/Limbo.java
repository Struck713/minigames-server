package com.noah.mg.game.games;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.tnttag.kit.DefaultKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;

import java.util.Arrays;
import java.util.List;

public class Limbo extends Game {
    @Override
    public void load() {
        this.setName("Limbo");
        this.setShortName("LB");

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(360);

        this.setGameScoreboard(new GameScoreboard(this) {
            @Override
            public List<String> init() {
                return Arrays.asList(
                        "This game does not have",
                        "a proper scoreboard.",
                        ScoreboardWrapper.BLANK,
                        "Sorry!");
            }

            @Override
            public void update(ScoreboardWrapper wrapper, PlayerData player) {

            }
        });
        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
    }

    @Override
    public void start() {

    }

    @Override
    public void update() {

    }

    @Override
    public void stop() {

    }
}
