package com.noah.mg.game.map;

import com.noah.mg.Hub;
import com.noah.mg.game.games.blockhunt.BlockHuntMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MapDraftTest {

    private static final MapPoint SPAWN = new MapPoint(1.5, 65, -2.5, -90f, 15f);
    private static final MapPoint ZOMBIE = new MapPoint(4.5, 70, 4.5, 180f, 0f);

    @TempDir
    File folder;

    private <T> T read(String file, Class<T> type) throws IOException {
        return Hub.GSON.fromJson(Files.readString(new File(this.folder, file).toPath()), type);
    }

    private void write(String file, String content) throws IOException {
        Files.writeString(new File(this.folder, file).toPath(), content);
    }

    @Test
    void writesFilesTheGameReads() throws IOException {
        MapDraft draft = MapDraft.open(this.folder, "Castle");
        draft.getInformation().setDescription("A castle.");
        draft.getInformation().addAuthor("Steve");
        draft.getMap().addPoint("spawns", SPAWN);
        draft.getMap().addPoint("zombie", ZOMBIE);
        draft.save(this.folder);

        MapInformation information = this.read("config.json", MapInformation.class);
        assertEquals("Castle", information.getName());
        assertEquals("A castle.", information.getDescription());
        assertEquals(List.of("Steve"), information.getAuthors());

        Map map = this.read("data.json", Map.class);
        assertEquals(List.of(SPAWN), map.getPoints());
        assertEquals(List.of(ZOMBIE), map.getPoints("zombie"));
    }

    @Test
    void keepsWhatIsAlreadyInTheFiles() throws IOException {
        this.write("config.json", "{ \"name\": \"Old\", \"description\": \"Kept.\", \"authors\": [\"Alex\"] }");
        this.write("data.json", "{ \"disguises\": [\"MELON\"], \"points\": { \"zombie\": [ { \"x\": 4.5, \"y\": 70, \"z\": 4.5, \"yaw\": 180 } ] } }");

        MapDraft draft = MapDraft.open(this.folder, "New");
        draft.getMap().addPoint("spawns", SPAWN);
        draft.save(this.folder);

        MapInformation information = this.read("config.json", MapInformation.class);
        assertEquals("New", information.getName());
        assertEquals("Kept.", information.getDescription());
        assertEquals(List.of("Alex"), information.getAuthors());

        BlockHuntMap map = this.read("data.json", BlockHuntMap.class);
        assertEquals(List.of(SPAWN), map.getPoints());
        assertEquals(List.of(ZOMBIE), map.getPoints("zombie"));
        assertEquals("[\"MELON\"]", Hub.GSON.toJson(this.read("data.json", com.google.gson.JsonObject.class).get("disguises")));
    }

    @Test
    void removesClearedGroups() throws IOException {
        this.write("data.json", "{ \"points\": { \"spawns\": [ { \"x\": 0, \"y\": 0, \"z\": 0 } ], \"zombie\": [] } }");

        MapDraft draft = MapDraft.open(this.folder, "Castle");
        draft.getMap().clearPoints("zombie");
        draft.save(this.folder);
        assertNull(this.read("data.json", Map.class).getPoints("zombie"));
        assertEquals(1, this.read("data.json", Map.class).getPoints().size());

        draft.getMap().clearPoints();
        draft.save(this.folder);
        assertNull(this.read("data.json", Map.class).getPoints());
    }

    @Test
    void refusesToReplaceAFileItCannotRead() throws IOException {
        this.write("data.json", "{ not json");

        assertThrows(IOException.class, () -> MapDraft.open(this.folder, "Castle"));
    }

}
