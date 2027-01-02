package com.noah.mg.game.map;

import com.noah.mg.ServerConstants;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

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

        // the folder is a throwaway copy, so there is nothing worth saving
        if (!Bukkit.unloadWorld(world, false)) throw new IllegalStateException("The server would not unload " + world.getName());
        this.world = null;

        try {
            FileUtils.deleteDirectory(world.getWorldFolder());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<MapPoint> getPoints() { return this.getPoints("spawns"); }
    public List<MapPoint> getPoints(String key) { return this.points == null ? null : this.points.get(key); }

    /**
     * Hands out the spawns in a random order, sharing them only once there are more players than spawns.
     *
     * @return one spawn per player
     */
    public List<MapPoint> assignSpawns(int playerCount, Random random) {
        List<MapPoint> spawns = this.getPoints();
        if (spawns == null || spawns.isEmpty()) {
            throw new IllegalStateException("Map '" + this.information.getName() + "' has no spawn points.");
        }

        List<MapPoint> shuffled = new ArrayList<>(spawns);
        Collections.shuffle(shuffled, random);
        return IntStream.range(0, playerCount)
                .mapToObj(player -> shuffled.get(player % shuffled.size()))
                .toList();
    }

    public Set<String> getPointGroups() { return this.points == null ? Set.of() : this.points.keySet(); }

    public void addPoint(String group, MapPoint point) {
        if (this.points == null) this.points = new LinkedHashMap<>();
        this.points.computeIfAbsent(group, key -> new ArrayList<>()).add(point);
    }

    public void clearPoints(String group) {
        if (this.points != null) this.points.remove(group);
    }

    public void clearPoints() {
        this.points = null;
    }

    public boolean isLoaded() { return this.world != null; }

}
