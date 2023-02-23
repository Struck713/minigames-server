package com.noah.mg.game.games.ma;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.murder.kits.DefaultKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;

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
            addAll(MicroGames.describe());
        }});

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setPregameTime(0);
        this.setLobbyTime(60);
        this.setUnending(true);
        this.setGameScoreboard(new MicroArcadeScoreboard(this));

        this.canSwapHands(false);
        this.canDropItems(false);

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
    }

    private MicroGames next;
    private MicroGame active;

    private int waiting;
    private int endClock;
    private int preClock;
    private int gameClock;

    @Override
    public void start() {
        this.teleportPlayersToSpawn();

        this.endClock = 0;
        this.gameClock = 0;
        this.preClock = 10;
        this.waiting = 30;
    }

    @Override
    public void update() {
        if (this.active == null) {
            if (this.endClock >= 0) {
                this.endLoop();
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
            this.preLoop();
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

    public void preLoop() {
        this.preClock--;
        if (this.preClock == 0) this.active.start();
    }

    public void endLoop() {
        if (this.endClock == 0) {
            this.teleportPlayersToSpawn();
            this.waiting = 30;

            this.next = MicroGames.random();
            this.sendGameMessage("The next game has been chosen: " + ChatColor.AQUA + this.next.getName());
            this.sendGameMessage("The game will begin in " + ChatColor.WHITE + this.waiting + ChatColor.GRAY + " seconds!");
        }
        this.endClock--;
    }

    @Override
    public void stop() {
        if (this.active != null) {
            this.active.end();
            this.active = null;
        }
        this.waiting = 30;
    }

    @Override
    public boolean playerDamage(PlayerData player) {
        return true;
    }

    @Override
    public boolean playerDamage(PlayerData player, PlayerData attacker) {
        return true;
    }

    @Override
    public boolean entityDeath(PlayerData player, LivingEntity entity) {
        if (this.active == null) return true;
        return this.active.entityDeath(player, entity);
    }

    @Override
    public boolean entityDamage(PlayerData player, LivingEntity entity) {
        if (this.active == null) return true;
        return this.active.entityDamage(player, entity);
    }

    private void teleportPlayersToSpawn() {
        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> points = map.getPoints();
        for (PlayerData player : this.getAlive()) {
            MapPoint point = points.get(0);
            player.teleport(point.toLocation(world));

            //Player bukkitPlayer = player.toBukkit();
        }
    }

}
