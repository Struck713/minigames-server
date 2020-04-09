package com.noah.smg.util;

import com.noah.smg.game.map.MapPoint;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;

public class ServerConstants {
    public static final File PLAYER_DATA_LOCATION;
    public static final File MAP_LOCATION;
    public static final String SPAWN_WORLD = "world";
    public static final MapPoint SPAWN_POINT;
    public static final MapPoint GAME_LOBBY_POINT;

    static {
        PLAYER_DATA_LOCATION = new File("plugins/Hub/players/");
        MAP_LOCATION = new File("plugins/Hub/maps/");
        SPAWN_POINT = new MapPoint(0.5, 66.0, 0.5);
        GAME_LOBBY_POINT = new MapPoint(0.5, 66.0, 0.5);
    }

    public static Location getSpawnLocation() {
        final World world = getHubWorld();
        return ServerConstants.SPAWN_POINT.toLocation(world);
    }

    public static Location getGameLobbyLocation() {
        final World world = getHubWorld();
        return ServerConstants.GAME_LOBBY_POINT.toLocation(world);
    }

    public static World getHubWorld() {
        return Bukkit.getWorld("world");
    }
}
