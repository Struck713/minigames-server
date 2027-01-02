package com.noah.mg;

import java.io.File;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.Locale;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;

import com.noah.mg.game.map.MapPoint;

public class ServerConstants {

    public static final String SERVER_NAME = "SlimeCraft";
    public static final String SERVER_URL = "play.slimecraft.net";
    public static final String PRIMARY_COLOR = ChatColor.translateAlternateColorCodes('&', "&x&0&B&E&7&3&6");
    public static final Locale LOCALE = Locale.ENGLISH;
    public static final ZoneId TIME_ZONE = ZoneId.of("US/Eastern");

    public static final String RESOURCE_PACK = "https://www.dropbox.com/s/pnvvnboxnpy77l4/SlimeCraft.zip?dl=1";
    public static final byte[] RESOURCE_PACK_HASH = HexFormat.of().parseHex("226B9D7B93DAB2A5FF0E246488CBD50334C6EF4A");

    public static final String HUB_WORLD = "world";
    public static final MapPoint SPAWN_POINT = new MapPoint(73.5, 67, 0.5, -90, 0);

    public static final File MAP_DIRECTORY = new File("maps/");

    public static final String GAMELOBBY_WORLD = "world_gamelobby";
    public static final MapPoint GAMELOBBY_POINT = new MapPoint(1.5, 65, -1.5);
    public static final MapPoint[] GAMELOBBY_FIREWORK_SPAWNS = {
            new MapPoint(5.5,62, 3.5), new MapPoint(6.5, 62,2.5),
            new MapPoint(6.5,62, -5.5), new MapPoint(5.5,62, -6.5),
            new MapPoint(-2.5,62, -6.5), new MapPoint(-3.50, 62.00, -5.50),
            new MapPoint(-3.5,62, 2.5), new MapPoint(-2.5,62, 3.5)
    };

    public static Location getSpawnLocation() {
        final World world =  Bukkit.getWorld(ServerConstants.HUB_WORLD);
        return ServerConstants.SPAWN_POINT.toLocation(world);
    }

    public static Location getGameLobbyLocation() {
        final World world = Bukkit.getWorld(ServerConstants.GAMELOBBY_WORLD);
        return ServerConstants.GAMELOBBY_POINT.toLocation(world);
    }
}
