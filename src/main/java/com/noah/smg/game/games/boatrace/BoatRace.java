package com.noah.smg.game.games.boatrace;

import com.noah.smg.game.Game;
import com.noah.smg.game.games.boatrace.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.world.Cuboid;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.List;

public class BoatRace extends Game {

    private PlayerDataManager playerManager;

    public BoatRace(PlayerDataManager playerManager) {
        this.playerManager = playerManager;

        this.setName("Boat Race");
        this.setShortName("BR");
        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(300);
        this.setGameScoreboard(new BoatRaceScoreboard(this));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
    }

    @Override
    public void load() {}

    private Cuboid region;

    @Override
    public void start() {
        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getData().getPoints();
        MapPoint a = filePoints.get(0);
        MapPoint b = filePoints.get(1);

        this.region = new Cuboid(a.toLocation(world), b.toLocation(world));

        for (PlayerData player : this.getAlive()) {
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
