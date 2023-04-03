package com.noah.mg;

import com.noah.mg.game.map.MapPoint;
import com.noah.mg.util.HashUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;

import javax.xml.datatype.DatatypeConstants;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.Locale;

public class ServerConstants {

    public static final String SERVER_NAME = "SlimeCraft";
    public static final String SERVER_URL = "play.slimecraft.net";
    public static final String PRIMARY_COLOR = ChatColor.translateAlternateColorCodes('&', "&x&0&B&E&7&3&6");
    public static final Locale LOCALE = Locale.ENGLISH;
    public static final ZoneId TIME_ZONE = ZoneId.of("US/Eastern");

    public static final String RESOURCE_PACK = "https://www.dropbox.com/s/pnvvnboxnpy77l4/SlimeCraft.zip?dl=1";
    public static final byte[] RESOURCE_PACK_HASH = HashUtil.toBytes("2E41FB7C1544848C57189C00829D5CB6526B63D5");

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
