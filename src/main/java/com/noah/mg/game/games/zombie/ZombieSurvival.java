package com.noah.mg.game.games.zombie;

import com.noah.mg.game.Game;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.RandomUtil;
import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Zombie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ZombieSurvival extends Game {


    @Override
    public void load() {
        this.setName("Zombie Survival");
        this.setShortName("ZS");
        this.setInformation(
                "Survive all 50 waves!"
        );

        this.setMinPlayers(1);
        this.setMaxPlayers(8);
        this.setLobbyTime(60);
        this.setUnending(true);
        this.setGameScoreboard(new ZombieSurvivalScoreboard(this, this.getPlayerManager()));
    }

    @Getter(AccessLevel.PACKAGE) private int wave;
    private java.util.Map<SlimePlayer, Integer> gems;

    @Override
    public void start() {

        this.setCompetitive(true);

        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = new ArrayList<>(map.getPoints());

        this.wave = 1;
        this.gems = new HashMap<>();

        for (SlimePlayer player : this.getAlive()) {
            MapPoint point = RandomUtil.random(filePoints);
            player.teleport(point.toLocation(world));
            filePoints.remove(point);

            this.gems.put(player, 0);
        }
    }

    @Override
    public void update() {

    }

    @Override
    public void stop() {

    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker) {
        return true;
    }

    @Override
    public boolean entityDamage(SlimePlayer player, LivingEntity entity) {
        if (!(entity instanceof Zombie)) return true;
        giveGems(player, 3);
        return false;
    }

    @Override
    public boolean playerDamage(SlimePlayer player) {
        return false;
    }

    public int giveGems(SlimePlayer player, int amount) {
        player.sendMessage(ChatColor.GOLD + "+" + amount);
        return this.gems.put(player, getGems(player) + amount);
    }

    public int getGems(SlimePlayer player) {
        return this.gems.getOrDefault(player, 0);
    }

}
