package com.noah.smg.game.games.zombie;

import com.noah.smg.game.Game;
import com.noah.smg.game.games.zombie.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;

public class ZombieSurvival extends Game {

    public ZombieSurvival() {
        this.setName("Zombie Survival");
        this.setShortName("ZS");
        this.setInformation(
                "Survive all 50 waves!"
        );

        this.setMinPlayers(1);
        this.setMaxPlayers(8);
        this.setLobbyTime(60);
        this.setGameTime(-1);
        this.setGameScoreboard(new ZombieSurvivalScoreboard(this, null));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
    }

    @Override
    public void load() {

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
