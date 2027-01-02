package com.noah.mg.game;

import com.noah.mg.Hub;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapInformation;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;

/** Turns the map a lobby chose into a world of its own, and cleans up when that fails or is no longer wanted. */
class LobbyMapLoader {

    private final Hub plugin;
    private final LatestTask mapCopy;
    /** Asked for each time, because a game has no name yet when its lobby is made. */
    private final Supplier<String> worldName;

    LobbyMapLoader(Hub plugin, Executor mapCopyExecutor, Supplier<String> worldName) {
        this.plugin = plugin;
        this.worldName = worldName;
        this.mapCopy = new LatestTask(mapCopyExecutor, task -> {
            // nothing can be scheduled during shutdown, and there is no one left to hand the map to
            if (plugin.isEnabled()) Bukkit.getScheduler().runTask(plugin, task);
        });
    }

    /**
     * Copies the map in the background, then loads it. Exactly one of the callbacks runs, on the main
     * thread, unless {@link #cancel} or another load comes first.
     */
    void load(MapInformation mapInformation, Game game, Consumer<Map> loaded, Consumer<Exception> failed) {
        String name = this.worldName.get();
        // createWorld would hand back this old world instead of loading the new files
        if (Bukkit.getWorld(name) != null) {
            failed.accept(new IllegalStateException("The world " + name + " is still loaded"));
            return;
        }

        File worldFolder = this.getWorldFolder();
        Class<? extends Map> mapClass = game.getMapClass();
        java.util.Map<String, Integer> requiredPoints = game.getRequiredPoints();
        this.mapCopy.start(
                () -> mapInformation.copyTo(worldFolder, mapClass, requiredPoints),
                map -> {
                    try {
                        mapInformation.createWorld(map, name);
                    } catch (RuntimeException e) {
                        this.discardHalfLoadedWorld(name);
                        failed.accept(e);
                        return;
                    }
                    loaded.accept(map);
                },
                failed);
    }

    /** Drops a load that has not finished. */
    void cancel() {
        this.mapCopy.cancel(this::deleteWorldFolder);
    }

    /** A world that got part of the way would block every later load in this lobby. */
    private void discardHalfLoadedWorld(String name) {
        World world = Bukkit.getWorld(name);
        try {
            if (world != null) Bukkit.unloadWorld(world, false);
        } catch (RuntimeException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not unload the half loaded world " + name, e);
        }
        this.deleteWorldFolder();
    }

    private File getWorldFolder() {
        return new File(Bukkit.getWorldContainer(), this.worldName.get());
    }

    private void deleteWorldFolder() {
        File worldFolder = this.getWorldFolder();
        try {
            FileUtils.deleteDirectory(worldFolder);
        } catch (IOException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not delete " + worldFolder, e);
        }
    }

}
