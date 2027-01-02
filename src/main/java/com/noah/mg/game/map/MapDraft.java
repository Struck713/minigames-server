package com.noah.mg.game.map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.noah.mg.Hub;
import lombok.Getter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/** A map being built: what will go into its config.json and data.json. */
@Getter
public class MapDraft {

    private static final String CONFIG_FILE = "config.json";
    private static final String DATA_FILE = "data.json";

    private final MapInformation information;
    private final Map map;

    private MapDraft(MapInformation information, Map map) {
        this.information = information;
        this.map = map;
    }

    /** Starts from the files already in the folder, if there are any. */
    public static MapDraft open(File folder, String name) throws IOException {
        MapInformation information = read(new File(folder, CONFIG_FILE), MapInformation.class);
        if (information == null) information = new MapInformation();
        information.setName(name);
        if (information.getDescription() == null) information.setDescription("");

        Map map = read(new File(folder, DATA_FILE), Map.class);
        return new MapDraft(information, map == null ? new Map() : map);
    }

    public void save(File folder) throws IOException {
        File dataFile = new File(folder, DATA_FILE);
        // A game's own map class may read entries this one does not know, so those are carried over.
        JsonObject data = read(dataFile, JsonObject.class);
        if (data == null) data = new JsonObject();
        data.remove("points");
        for (var entry : Hub.GSON.toJsonTree(this.map, Map.class).getAsJsonObject().entrySet()) {
            data.add(entry.getKey(), entry.getValue());
        }

        Files.writeString(new File(folder, CONFIG_FILE).toPath(), Hub.GSON.toJson(this.information));
        Files.writeString(dataFile.toPath(), Hub.GSON.toJson(data));
    }

    /** @return null if the file is missing or empty */
    private static <T> T read(File file, Class<T> type) throws IOException {
        if (!file.exists()) return null;
        try {
            return Hub.GSON.fromJson(Files.readString(file.toPath()), type);
        } catch (JsonParseException e) {
            throw new IOException(file.getName() + " is not valid JSON", e);
        }
    }

}
