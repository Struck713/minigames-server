package com.noah.mg.game.map;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameItems;
import com.noah.mg.util.FileUtil;
import lombok.Getter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Getter
public class MapStore {

    private static final Logger LOGGER = Logger.getLogger("MapStore");

    private List<MapInformation> maps;

    public MapStore(GameItems game) {
        this.maps = new ArrayList<>();

        File directory = ServerConstants.MAP_DIRECTORY;
        if (!directory.exists()) directory.mkdirs();

        directory = new File(ServerConstants.MAP_DIRECTORY, game.getName() + "/");
        if (!directory.exists()) directory.mkdirs();

        LOGGER.info("Loading maps for " + game.getName() + ":");
        for (File mapDirectory : directory.listFiles()) {
            if (!mapDirectory.isDirectory()) continue;

            File config = new File(mapDirectory, "config.json");
            if (!config.exists()) continue;

            String rawJson = FileUtil.read(config);
            MapInformation mapInformation = Hub.GSON.fromJson(rawJson, MapInformation.class);
            mapInformation.setFolder(mapDirectory);

            this.maps.add(mapInformation);
            LOGGER.info("| " + mapInformation.getName() + " by " + mapInformation.getAuthors());
        }
    }

    public MapInformation getByName(String name) {
        return this.maps.stream()
                .filter(map -> map.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public boolean hasNoMaps() {
        return this.maps.isEmpty();
    }

}
