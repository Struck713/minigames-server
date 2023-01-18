package com.noah.smg.game.map;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.FileUtil;
import com.noah.smg.util.ServerConstants;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class MapManager {

    private MapVoteInventory mapVoteInventory;
    private HashMap<UUID, String> votes;
    private ArrayList<Map> maps;

    public MapManager(Hub hub, GameHandler gameHandler, PlayerDataManager playerManager, GameLobby gameLobby) {
        this.votes = new HashMap<>();
        this.maps = new ArrayList<>();

        File directory = ServerConstants.MAP_LOCATION;
        if (!directory.exists()) directory.mkdirs();

        directory = new File(ServerConstants.MAP_LOCATION, gameLobby.getGame().getName() + "/");
        if (!directory.exists()) directory.mkdirs();

        for (final File file : directory.listFiles()) this.load(file);
        this.mapVoteInventory = new MapVoteInventory(hub, gameHandler, playerManager, this);

    }

    public void load(File directory) {
        if (!directory.isDirectory()) return;
        File config = new File(directory, "map.json");
        if (!config.exists()) return;

        String rawJson = FileUtil.read(config);
        MapData data = Hub.GSON.fromJson(rawJson, MapData.class);
        this.maps.add(new Map(directory, data));
    }

    public boolean vote(PlayerData player, Map map) {
        final UUID uuid = player.getUUID();
        if (this.votes.containsKey(uuid)) {
            return false;
        }
        this.votes.put(uuid, map.getData().getName());
        return true;
    }

    public Map highestVoted() {
        Map top = null;
        int topVotes = 0;
        for (final Map map : this.maps) {
            final int votes = this.getVotes(map);
            if (votes >= topVotes) {
                top = map;
                topVotes = votes;
            }
        }
        return top;
    }

    public void reset() {
        this.votes.clear();
    }

    public int getVotes(Map map) {
        int vote = 0;
        for (String name : this.votes.values()) {
            final Map val = this.getByName(name);
            if (map.equals(val)) {
                ++vote;
            }
        }
        return vote;
    }

    public Map getByName(String name) {
        return this.maps.stream()
                .filter(map -> map.getData().getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public HashMap<UUID, String> getVotes() {
        return this.votes;
    }

    public ArrayList<Map> getMaps() {
        return this.maps;
    }

    public MapVoteInventory getMapVoteInventory() {
        return mapVoteInventory;
    }

}
