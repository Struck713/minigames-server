package com.noah.mg.game.map;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.google.common.reflect.TypeToken;
import com.google.gson.TypeAdapter;
import com.noah.mg.Hub;
import com.noah.mg.game.GameLobby;
import com.noah.mg.util.FileUtil;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

@Getter
public class MapInformation {

    @Setter protected transient File folder;

    private String name;
    private String description;
    private List<String> authors;

    public Map load(GameLobby lobby) {
        File config = new File(this.folder, "data.json");
        if (!config.exists()) return null;

        String rawJson = FileUtil.read(config);
        Map map = Hub.GSON.fromJson(rawJson, Map.class);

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
        world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        world.setGameRule(GameRule.DO_MOB_LOOT, false);
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
        world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        world.setClearWeatherDuration(Integer.MAX_VALUE);
        map.setWorld(world);

        return map;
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
