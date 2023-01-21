package com.noah.smg.util;

import com.noah.smg.game.map.MapPoint;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;

public class ServerConstants {

    public static final String SERVER_NAME = "SlimeCraft";
    public static final ChatColor PRIMARY_COLOR = ChatColor.GREEN;

    public static final File MAP_DIRECTORY;
    public static final String HUB_WORLD = "world";
    public static final MapPoint SPAWN_POINT;
    public static final MapPoint GAME_LOBBY_POINT;

    static {
        MAP_DIRECTORY = new File("plugins/Hub/maps/");
        SPAWN_POINT = new MapPoint(0.5, 66, 14.5);
        GAME_LOBBY_POINT = new MapPoint(0.5, 66, 0.5);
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
        return Bukkit.getWorld(HUB_WORLD);
    }
}
