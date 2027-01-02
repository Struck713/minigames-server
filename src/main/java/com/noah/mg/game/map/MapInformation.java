package com.noah.mg.game.map;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import com.google.gson.JsonParseException;
import com.noah.mg.Hub;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class MapInformation {

    private static final Set<String> FILES_NOT_COPIED = Set.of("uid.dat", "session.lock");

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

    /**
     * Replaces {@code worldFolder} with a copy of this map. Slow, and safe to call off the main thread.
     * @return the copy's data, which has no world until {@link #createWorld}
     * @throws IOException if the copy failed or is not playable. The folder is removed again.
     */
    public Map copyTo(File worldFolder, Class<? extends Map> mapClass, java.util.Map<String, Integer> requiredPoints) throws IOException {
        FileUtils.deleteDirectory(worldFolder);
        try {
            // a copy is a world of its own, so it must not take over the template's identity or lock
            FileUtils.copyDirectory(this.folder, worldFolder, file -> !FILES_NOT_COPIED.contains(file.getName()));
            return this.readData(worldFolder, mapClass, requiredPoints);
        } catch (IOException | RuntimeException e) {
            FileUtils.deleteDirectory(worldFolder);
            throw e;
        }
    }

    /** Loads the copied folder as a world. Main thread only. */
    public void createWorld(Map map, String worldName) {
        World world = Bukkit.createWorld(new WorldCreator(worldName));
        if (world == null) throw new IllegalStateException("The server could not create the world " + worldName);

        world.setGameRule(GameRule.SPAWN_MOBS, false);
        world.setGameRule(GameRule.MOB_DROPS, false);
        world.setGameRule(GameRule.ADVANCE_TIME, false);
        world.setGameRule(GameRule.ADVANCE_WEATHER, false);
        world.setGameRule(GameRule.SHOW_ADVANCEMENT_MESSAGES, false);
        world.setClearWeatherDuration(Integer.MAX_VALUE);
        map.setWorld(world);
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
        List<String> problems = this.problems(map, requiredPoints);
        if (!problems.isEmpty()) throw new IOException(String.join(", ", problems));

        map.setInformation(this);
        return map;
    }

    /**
     * @param requiredPoints the least number of points a game needs in each group
     * @return everything that stops the map being played, empty if nothing does
     */
    List<String> problems(Map map, java.util.Map<String, Integer> requiredPoints) {
        List<String> problems = new ArrayList<>();
        if (isBlank(this.name)) problems.add("config.json has no name");
        if (isBlank(this.description)) problems.add("config.json has no description");

        new TreeMap<>(requiredPoints).forEach((group, minimum) -> {
            List<MapPoint> points = Objects.requireNonNullElse(map.getPoints(group), List.of());
            if (points.stream().anyMatch(Objects::isNull)) problems.add("data.json has an empty entry in \"" + group + "\"");
            else if (points.size() < minimum) problems.add("data.json needs at least " + minimum + " points in \"" + group + "\" but has " + points.size());
        });
        return problems;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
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
