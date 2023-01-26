package com.noah.smg.util;

import com.noah.smg.game.map.MapPoint;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;

public class ServerConstants {

    public static final String SERVER_NAME = "SlimeCraft";
    public static final String SERVER_URL = "play.slimecraft.net";
    public static final ChatColor PRIMARY_COLOR = ChatColor.GREEN;

    public static final File MAP_DIRECTORY;
    public static final String HUB_WORLD = "world";
    public static final String GAMELOBBY_WORLD = "world_gamelobby";

    public static final MapPoint SPAWN_POINT;
    public static final MapPoint GAMELOBBY_POINT;

    static {
        MAP_DIRECTORY = new File("plugins/Hub/maps/");
        SPAWN_POINT = new MapPoint(73.5, 80, 0.5);
        GAMELOBBY_POINT = new MapPoint(1.5, 65, -1.5);
    }

    public static Location getSpawnLocation() {
        final World world =  Bukkit.getWorld(ServerConstants.HUB_WORLD);
        return ServerConstants.SPAWN_POINT.toLocation(world);
    }

    public static Location getGameLobbyLocation() {
        final World world = Bukkit.getWorld(ServerConstants.GAMELOBBY_WORLD);
        return ServerConstants.GAMELOBBY_POINT.toLocation(world);
    }
}
