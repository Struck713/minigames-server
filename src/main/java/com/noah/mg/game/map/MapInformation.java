package com.noah.mg.game.map;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import com.google.gson.JsonParseException;
import com.noah.mg.Hub;
import com.noah.mg.game.GameLobby;
import com.noah.mg.util.FileUtil;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class MapInformation {

    @Setter protected transient File folder;

    @Setter private String name;
    @Setter private String description;
    private List<String> authors;

    /**
     * Reads the map in a folder and checks that it can be played.
     * @throws IOException saying what is wrong with it
     */
    public static MapInformation read(File folder, Class<? extends Map> mapClass, java.util.Map<String, Integer> requiredPoints) throws IOException {
        MapInformation information = readJson(new File(folder, "config.json"), MapInformation.class);
        information.setFolder(folder);
        information.readData(folder, mapClass, requiredPoints);
        return information;
    }

    public Map load(GameLobby lobby) {
        File config = new File(this.folder, "data.json");
        if (!config.exists()) return null;

        String rawJson = FileUtil.read(config);
        Map map = Hub.GSON.fromJson(rawJson, lobby.getGame().getMapClass());

        map.setInformation(this);
        if (map.isLoaded()) {
            System.out.println("uh oh!");
            return map;
        }

        String name = lobby.getName(true);
        try {
            FileUtils.copyDirectory(this.folder, new File(name + "/"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        World world = Bukkit.createWorld(new WorldCreator(name));
        world.setGameRule(GameRule.SPAWN_MOBS, false);
        world.setGameRule(GameRule.MOB_DROPS, false);
        world.setGameRule(GameRule.ADVANCE_TIME, false);
        world.setGameRule(GameRule.ADVANCE_WEATHER, false);
        world.setGameRule(GameRule.SHOW_ADVANCEMENT_MESSAGES, false);
        world.setClearWeatherDuration(Integer.MAX_VALUE);
        map.setWorld(world);

        return map;
    }

    public void addAuthor(String author) {
        if (this.authors == null) this.authors = new ArrayList<>();
        this.authors.add(author);
    }

    public void removeAuthor(String author) {
        if (this.authors != null) this.authors.remove(author);
    }

    private Map readData(File folder, Class<? extends Map> mapClass, java.util.Map<String, Integer> requiredPoints) throws IOException {
        Map map = readJson(new File(folder, "data.json"), mapClass);
        List<String> problems = MapValidation.problems(this, map, requiredPoints);
        if (!problems.isEmpty()) throw new IOException(String.join(", ", problems));

        map.setInformation(this);
        return map;
    }

    private static <T> T readJson(File file, Class<T> type) throws IOException {
        if (!file.isFile()) throw new IOException(file.getName() + " is missing");
        try {
            T value = Hub.GSON.fromJson(Files.readString(file.toPath()), type);
            if (value == null) throw new IOException(file.getName() + " is empty");
            return value;
        } catch (JsonParseException e) {
            throw new IOException(file.getName() + " is not valid: " + e.getMessage(), e);
        }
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

}
