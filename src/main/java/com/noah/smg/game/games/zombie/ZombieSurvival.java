package com.noah.smg.game.games.zombie;

import com.noah.smg.game.Game;
import com.noah.smg.game.games.zombie.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.world.Cuboid;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.HashMap;
import java.util.List;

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
        this.setUnending(true);
        this.setGameScoreboard(new ZombieSurvivalScoreboard(this, null));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
    }

    private int wave;
    private java.util.Map<PlayerData, Integer> gems;
    private Cuboid region;

    @Override
    public void load() {

    }

    @Override
    public void start() {

        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getData().getPoints();
        MapPoint a = filePoints.get(0);
        MapPoint b = filePoints.get(1);

        this.wave = 1;
        this.region = new Cuboid(a.toLocation(world), b.toLocation(world));
        this.gems = new HashMap<>();

        for (PlayerData player : this.getAlive()) {

            this.gems.put(player, 0);

            Location location = this.region.getRandom();
            player.toBukkit().teleport(location);
        }
    }

    @Override
    public void update() {

    }

    @Override
    public void stop() {

    }
}
