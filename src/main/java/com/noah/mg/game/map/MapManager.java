package com.noah.mg.game.map;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.GameManager;
import com.noah.mg.game.menu.MapVoteInventory;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.FileUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import java.util.logging.Logger;

public class MapManager {

    private static final Logger LOGGER = Logger.getLogger("MapManager");

    private MapVoteInventory mapVoteInventory;
    private HashMap<UUID, String> votes;
    private ArrayList<Map> maps;

    public MapManager(Hub hub, GameManager gameManager, PlayerManager playerManager, GameLobby gameLobby) {
        this.votes = new HashMap<>();
        this.maps = new ArrayList<>();

        File directory = ServerConstants.MAP_DIRECTORY;
        if (!directory.exists()) directory.mkdirs();

        directory = new File(ServerConstants.MAP_DIRECTORY, gameLobby.getGame().getName() + "/");
        if (!directory.exists()) directory.mkdirs();

        LOGGER.info("Loading maps for: " + gameLobby.getName());
        for (final File file : directory.listFiles()) this.load(file);
        this.mapVoteInventory = new MapVoteInventory(hub, gameManager, playerManager, this);
    }

    public void load(File directory) {
        if (!directory.isDirectory()) return;
        File config = new File(directory, "config.json");
        if (!config.exists()) return;

        String rawJson = FileUtil.read(config);
        Map map = Hub.GSON.fromJson(rawJson, Map.class);
        map.setFile(directory);

        this.maps.add(map);
        LOGGER.info("| Loaded the map: " + map.getName() + " from '" + directory.getPath() + "'");
    }

    public boolean vote(PlayerData player, Map map) {
        UUID uuid = player.getUUID();
        if (map.equals(this.votes.get(uuid))) return false;
        this.votes.put(uuid, map.getName());
        this.mapVoteInventory.update();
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

    public void reset(PlayerData player) { this.votes.remove(player.getUUID()); }
    public void reset() { this.votes.clear(); }

    public boolean hasNoMaps() {
        return this.maps.isEmpty();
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
                .filter(map -> name.startsWith(map.getName()))
                .findFirst()
                .orElse(null);
    }

    public ArrayList<Map> getMaps() {
        return this.maps;
    }

    public MapVoteInventory getMapVoteInventory() {
        return mapVoteInventory;
    }

}
