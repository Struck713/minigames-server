package com.noah.mg.game.games.ma;

import com.noah.mg.player.SlimePlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.LivingEntity;

public abstract class MicroGame {

    @Getter @Setter
    private MicroArcade game;

    public abstract void init();
    public abstract void start();
    public abstract void update();
    public abstract void end();

    public boolean entityDeath(SlimePlayer player, LivingEntity entity) { return true; }
    public boolean entityDamage(SlimePlayer player, LivingEntity entity) { return true; }

    public int getClock() { return 100; }
    public boolean isEnded() { return false; }



}
