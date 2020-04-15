package com.noah.smg.game.map;

import com.noah.smg.game.GameLobby;
import com.noah.smg.util.ServerConstants;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Map {
    private boolean loaded;
    private File file;
    private String name;
    private String description;
    private List<String> authors;
    private ArrayList<MapPoint> points;
    private UUID worldID;

    public Map(final File file, final String name, final String description, List<String> authors, final ArrayList<MapPoint> points) {
        this.loaded = false;
        this.file = file;
        this.name = name;
        this.description = description;
        this.authors = authors;
        this.points = points;
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    public void setLoaded(final boolean loaded) {
        this.loaded = loaded;
    }

    public File getFile() {
        return this.file;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public List<String> getAuthors() {
        return this.authors;
    }

    public ArrayList<MapPoint> getPoints() {
        return this.points;
    }

    public String authors() {
        int authorSize = authors.size();
        if (authorSize <= 0) {
            return "Nobody";
        }
        StringBuilder sb = new StringBuilder(authors.get(0));
        if (authorSize == 1) {
            return sb.toString();
        }
        for (int i = 0; i<authorSize; i++) {
            if (i == authorSize - 1) {
                sb.append(" and " + authors.get(i));
                continue;
            }
            sb.append(", " + authors.get(i));
        }
        String ret = sb.toString().trim();
        return ret;
    }

    public World load(final GameLobby lobby) {
        if (this.loaded || this.worldID != null) {
            return null;
        }
        final String worldName = lobby.getGame().getName() + "-" + lobby.getID();
        try {
            FileUtils.copyDirectory(this.file, new File(worldName + "/"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        final World world = Bukkit.createWorld(new WorldCreator(worldName));
        this.worldID = world.getUID();
        this.loaded = true;
        return world;
    }

    public void unload(final GameLobby lobby) {
        if (!this.loaded || this.worldID == null) {
            return;
        }
        final World world = this.getWorld();
        for (final Player player : world.getPlayers()) {
            player.teleport(ServerConstants.getSpawnLocation());
        }
        Bukkit.unloadWorld(world, false);
        try {
            FileUtils.deleteDirectory(world.getWorldFolder());
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.loaded = false;
        this.worldID = null;
    }

    public World getWorld() {
        final World world = Bukkit.getWorld(this.worldID);
        if (world == null) {
            return null;
        }
        return world;
    }

    @Override
    public String toString() {
        return "Map{loaded=" + this.loaded + ", name='" + this.name + '\'' + ", description='" + this.description + '\'' + ", authors=" + this.authors + ", points=" + this.points + '}';
    }
}
