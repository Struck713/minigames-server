package com.noah.mg.game.map;

import com.google.common.collect.Multimap;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameLobby;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.Collection;
import java.util.List;

public class Map {

    @Getter @Setter
    private transient MapInformation information;
    @Getter @Setter(AccessLevel.PACKAGE)
    private transient World world;

    private java.util.Map<String, List<MapPoint>> points;

    public Map() {}

    public void unload() {
        if (!isLoaded()) return;

        World world = this.getWorld();
        for (Player player : world.getPlayers()) player.teleport(ServerConstants.getSpawnLocation());

        Bukkit.unloadWorld(world, true);

        try {
            FileUtils.deleteDirectory(world.getWorldFolder());
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.world = null;
    }

    public List<MapPoint> getPoints() { return this.getPoints("spawns"); }
    public List<MapPoint> getPoints(String key) { return this.points.get(key); }

    public boolean isLoaded() { return this.world != null; }

}
