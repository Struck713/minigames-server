package com.noah.mg.game.map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapFilesTest {

    private static final java.util.Map<String, Integer> REQUIRED = java.util.Map.of("spawns", 1);
    private static final String CONFIG = "{ \"name\": \"Castle\", \"description\": \"A castle.\" }";
    private static final String DATA = "{ \"points\": { \"spawns\": [ { \"x\": 0.5, \"y\": 65, \"z\": 0.5 } ] } }";

    @TempDir Path directory;

    private File mapFolder(String config, String data) throws IOException {
        Path folder = Files.createDirectories(this.directory.resolve("castle"));
        if (config != null) Files.writeString(folder.resolve("config.json"), config);
        if (data != null) Files.writeString(folder.resolve("data.json"), data);
        return folder.toFile();
    }

    @Test
    void readsAValidMap() throws IOException {
        MapInformation information = MapInformation.read(this.mapFolder(CONFIG, DATA), Map.class, REQUIRED);

        assertEquals("Castle", information.getName());
    }

    @Test
    void saysWhichFileIsMissing() throws IOException {
        File folder = this.mapFolder(CONFIG, null);

        IOException problem = assertThrows(IOException.class, () -> MapInformation.read(folder, Map.class, REQUIRED));

        assertTrue(problem.getMessage().contains("data.json"), problem.getMessage());
    }

    @Test
    void rejectsJsonThatCannotBeRead() throws IOException {
        File folder = this.mapFolder("{ not json", DATA);

        IOException problem = assertThrows(IOException.class, () -> MapInformation.read(folder, Map.class, REQUIRED));

        assertTrue(problem.getMessage().contains("config.json"), problem.getMessage());
    }

}
