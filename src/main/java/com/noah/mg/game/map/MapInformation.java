package com.noah.mg.game.map;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.WorldCreator;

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
