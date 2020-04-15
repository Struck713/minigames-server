package com.noah.smg.game.map;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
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

    public MapManager(Hub hub, GameHandler gameHandler, PlayerManager playerManager, GameLobby gameLobby) {
        this.votes = new HashMap<>();
        this.maps = new ArrayList<>();
        File directory = ServerConstants.MAP_LOCATION;
        if (!directory.exists()) {
            directory.mkdirs();
        }
        directory = new File(ServerConstants.MAP_LOCATION, gameLobby.getGame().getName() + "/");
        if (!directory.exists()) {
            directory.mkdirs();
        }
        for (final File file : directory.listFiles()) {
            this.load(file);
        }

        this.mapVoteInventory = new MapVoteInventory(hub, gameHandler, playerManager, this);

    }

    public void load(final File directory) {
        if (!directory.isDirectory()) {
            return;
        }
        final File config = new File(directory, "mapData.yml");
        if (!config.exists()) {
            return;
        }
        final YamlConfiguration conf = YamlConfiguration.loadConfiguration(config);
        final String name = conf.getString("name");
        final String description = conf.getString("description");
        List<String> authors = conf.getStringList("authors");
        final ArrayList<MapPoint> points = new ArrayList<MapPoint>();
        final ConfigurationSection pointz = conf.getConfigurationSection("points");
        for (final String key : pointz.getKeys(false)) {
            final ConfigurationSection locationData = pointz.getConfigurationSection(key);
            final double x = locationData.getDouble("x");
            final double y = locationData.getDouble("y");
            final double z = locationData.getDouble("z");
            points.add(new MapPoint(x, y, z));
        }
        this.maps.add(new Map(directory, name, description, authors, points));
    }

    public boolean vote(final ConnectedPlayer player, final Map map) {
        final UUID uuid = player.getUUID();
        if (this.votes.containsKey(uuid)) {
            return false;
        }
        this.votes.put(uuid, map.getName());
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

    public int getVotes(final Map map) {
        int vote = 0;
        for (final String name : this.votes.values()) {
            final Map val = this.getByName(name);
            if (map.equals(val)) {
                ++vote;
            }
        }
        return vote;
    }

    public Map getByName(final String name) {
        for (final Map map : this.maps) {
            if (map.getName().equalsIgnoreCase(name)) {
                return map;
            }
        }
        return null;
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
