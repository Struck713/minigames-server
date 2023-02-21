package com.noah.mg.game.map;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameLobby;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.List;


@Getter
public class Map {

    // non-serialized
    @Setter private transient boolean loaded;
    @Setter(AccessLevel.PACKAGE) private transient File file;
    private transient World world;

    private String name;
    private String description;
    private List<String> authors;
    private List<MapPoint> points;

    public World load(GameLobby lobby) {
        if (this.loaded || this.world != null) return null;

        String name = lobby.getName()
                .replaceAll(" ", "_")
                .replaceAll("#", "_");
        try {
            FileUtils.copyDirectory(this.file, new File(name + "/"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.world = Bukkit.createWorld(new WorldCreator(name));
        this.world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        this.world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        this.world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
        this.world.setClearWeatherDuration(Integer.MAX_VALUE);
        this.loaded = true;

        return this.world;
    }

    public void unload() {
        if (!this.loaded || this.world == null) return;

        World world = this.getWorld();
        for (Player player : world.getPlayers()) {
            player.teleport(ServerConstants.getSpawnLocation());
        }

        Bukkit.unloadWorld(world, true);

        try {
            FileUtils.deleteDirectory(world.getWorldFolder());
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.loaded = false;
        this.world = null;
    }

    public String listAuthors() {
        if (this.authors == null || this.authors.isEmpty()) return "Nobody";

        int authorSize = this.authors.size();
        StringBuilder sb = new StringBuilder(ChatColor.WHITE + this.authors.get(0));
        if (authorSize == 1) return sb.toString();

        for (int i = 1; i < authorSize; i++) {
            if (i == authorSize - 1) {
                sb.append(ChatColor.GRAY + " and " + ChatColor.WHITE + this.authors.get(i));
                continue;
            }
            sb.append(ChatColor.GRAY + ", " + ChatColor.WHITE + this.authors.get(i));
        }

        sb.trimToSize();
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof String string) return this.name.equals(string);
        return super.equals(obj);
    }
}
