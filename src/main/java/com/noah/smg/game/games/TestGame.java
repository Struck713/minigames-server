package com.noah.smg.game.games;

import com.noah.smg.game.Game;
import com.noah.smg.game.games.tnttag.TNTTagScoreboard;
import com.noah.smg.game.games.tnttag.kit.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameScoreboard;

import java.util.Arrays;
import java.util.List;

public class TestGame extends Game {
    @Override
    public void load() {
        this.setName("Test");
        this.setShortName("TST");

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
