package com.noah.mg.game.games.ma;

import lombok.Getter;
import lombok.Setter;

public abstract class MicroGame {

    @Getter @Setter
    private MicroArcade game;

    public abstract void init();
    public abstract void start();
    public abstract void update();
    public abstract void end();

    public int getClock() { return 100; }
    public boolean isEnded() { return false; }



}
