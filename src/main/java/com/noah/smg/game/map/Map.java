package com.noah.smg.game.map;

import com.noah.smg.game.GameLobby;
import com.noah.smg.util.ServerConstants;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ToString
public class Map {

    @Getter @Setter private boolean loaded;
    @Getter private File file;
    @Getter private MapData data;
    private UUID worldID;

    public Map(File file, MapData data) {
        this.loaded = false;
        this.file = file;
        this.data = data;
    }

    public String authors() {
        List<String> authors = this.data.getAuthors();
        if (authors == null || authors.isEmpty()) return "Nobody";

        int authorSize = authors.size();
        StringBuilder sb = new StringBuilder(authors.get(0));
        if (authorSize == 1) return sb.toString();

        for (int i = 0; i < authorSize; i++) {
            if (i == authorSize - 1) {
                sb.append(" and " + authors.get(i));
                continue;
            }
            sb.append(", " + authors.get(i));
        }

        sb.trimToSize();
        return sb.toString();
    }

    public World load(final GameLobby lobby) {
        if (this.loaded || this.worldID != null) {
            return null;
        }
        final String worldName = lobby.getGame().getName() + "-" + lobby.getId();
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

    public void unload() {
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

}
