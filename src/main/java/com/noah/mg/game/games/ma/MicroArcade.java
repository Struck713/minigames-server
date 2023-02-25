package com.noah.mg.game.games.ma;

import com.noah.mg.game.Game;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.player.PlayerUtil;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class MicroArcade extends Game {

    @Override
    public void load() {
        this.setName("Micro Arcade");
        this.setShortName("MA");

        this.setInformation(new ArrayList<>() {{
            add("Play games and earn points. The player with the highest points at the end wins!");
            add(" ");
            add("The current games are:");
            addAll(MicroGame.Info.describe());
        }});

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setPregameTime(0);
        this.setLobbyTime(60);
        this.setUnending(true);
        this.setGameScoreboard(new MicroArcadeScoreboard(this));

        this.canSwapHands(false);
        this.canDropItems(false);
    }

    private MicroGame.Info next;
    private MicroGame active;

    private int waiting;
    private int endClock;
    private int preClock;
    private int gameClock;

    @Override
    public void start() {
        this.resetPlayers();

        this.endClock = 0;
        this.gameClock = 0;
        this.preClock = 10;
        this.waiting = 30;
    }

    @Override
    public void update() {
        if (this.active == null) {
            if (this.endClock >= 0) {
                if (this.endClock == 0) {
                    this.resetPlayers();
                    this.waiting = 30;

                    this.next = MicroGame.Info.CLAY_RUN;
                    this.sendGameMessage("The next game has been chosen: " + ChatColor.AQUA + this.next.getName());
                    this.sendGameMessage("The game will begin in " + ChatColor.WHITE + this.waiting + ChatColor.GRAY + " seconds!");
                }
                this.endClock--;
                return;
            }

            this.waiting--;
            this.sendGameActionBar(ChatColor.WHITE + Lang.number(this.waiting, "second") + ChatColor.GRAY + " until " + ChatColor.AQUA + this.next.getName() + ChatColor.GRAY + " starts!");

            if (this.waiting <= 0) {
                this.active = this.next.newInstance();
                this.active.setGame(this);

                this.active.init();
                this.gameClock = this.active.getClock();
                this.preClock = 10;
                this.sendGameMessage(ChatColor.AQUA + this.next.getName() + ChatColor.GRAY + " is starting in " + ChatColor.WHITE + Lang.number(this.preClock, "second") + ChatColor.GRAY + ".");
                return;
            }
            return;
        }

        if (this.preClock >= 0) {
            this.preClock--;
            if (this.preClock == 0) this.active.start();
            return;
        }

        this.gameClock--;
        if (this.gameClock <= 0 || this.active.isEnded()) {
            this.active.end();
            this.active.setGame(null);
            this.active = null;

            this.next = null;

            this.endClock = 10;
            return;
        }

        this.active.update();
    }

    @Override
    public void stop() {
        if (this.active != null) {
            this.active.end();
            this.active = null;
        }
    }

    @Override
    public boolean playerDamage(SlimePlayer player) {
        return true;
    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker) {
        return true;
    }

    @Override
    public boolean entityDeath(SlimePlayer player, LivingEntity entity) {
        if (this.active == null) return true;
        return this.active.entityDeath(player, entity);
    }

    @Override
    public boolean entityDamage(SlimePlayer player, LivingEntity entity) {
        if (this.active == null) return true;
        return this.active.entityDamage(player, entity);
    }

    private void resetPlayers() {
        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> points = map.getPoints();

        this.getAlive().clear();

        for (SlimePlayer player : this.getPlayers()) {
            this.getAlive().add(player);

            Player bukkitPlayer = player.toBukkit();
            PlayerUtil.clear(bukkitPlayer);
            bukkitPlayer.setGameMode(GameMode.ADVENTURE);

            MapPoint point = RandomUtil.random(points);
            player.teleport(point.toLocation(world));
        }
    }

}
