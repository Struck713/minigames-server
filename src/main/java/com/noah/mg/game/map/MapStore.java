package com.noah.mg.game.map;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameItems;
import lombok.Getter;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Getter
public class MapStore {

    private static final Logger LOGGER = Logger.getLogger("MapStore");

    private List<MapInformation> maps;

    public MapStore(GameItems game, Class<? extends Map> mapClass, java.util.Map<String, Integer> requiredPoints) {
        this.maps = new ArrayList<>();

        File directory = new File(ServerConstants.MAP_DIRECTORY, game.getName() + "/");
        if (!directory.exists()) directory.mkdirs();

        LOGGER.info("Loading maps for " + game.getName() + ":");
        for (File mapDirectory : directory.listFiles(File::isDirectory)) {
            try {
                MapInformation mapInformation = MapInformation.read(mapDirectory, mapClass, requiredPoints);
                this.maps.add(mapInformation);
                LOGGER.info("| " + mapInformation.getName() + " by " + mapInformation.getAuthors());
            } catch (IOException | RuntimeException e) {
                LOGGER.warning("Leaving out the map in " + mapDirectory.getPath() + ": " + e.getMessage());
            }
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
