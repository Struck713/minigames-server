package com.noah.mg.hub.world;

import com.google.gson.reflect.TypeToken;
import com.noah.mg.Hub;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorldManager {

    private static final Logger LOGGER = Logger.getLogger("WorldManager");
    private static final List<String> PROTECTED = Arrays.asList("world", "world_gamelobby");

    private final File worldsFile;

    public WorldManager() {
        this.worldsFile = new File("worlds.json");
        this.loadWorlds();
    }

    public void loadWorlds() {
        if (!this.worldsFile.exists()) return;

        String rawJson;
        try {
            rawJson = Files.readString(this.worldsFile.toPath());
        } catch (IOException e) {
            // Starting without the worlds would drop them from the file when the server stops.
            throw new UncheckedIOException("Could not read " + this.worldsFile, e);
        }

        Type listType = new TypeToken<List<String>>(){}.getType();
        List<String> worldList = Hub.GSON.fromJson(rawJson, listType);
        for (String name : worldList) create(name, false);
    }

    public void saveWorlds() {
        List<String> worldNames = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            worldNames.add(world.getName());
            Bukkit.unloadWorld(world, true);
        }

        try {
            Files.writeString(this.worldsFile.toPath(), Hub.GSON.toJson(worldNames));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not write " + this.worldsFile, e);
        }
    }

    public World create(String name, boolean newWorld) {
        World world = Bukkit.getWorld(name);
        if (world != null) return world;

        WorldCreator creator = new WorldCreator(name);
        creator.generateStructures(false);
        creator.generator(new VoidWorldGenerator());

        world = creator.createWorld();
        Block block = world.getBlockAt(0, 65, 0);

        if (newWorld) {
            if (block == null || block.getType() == Material.AIR) {
                block.setType(Material.STONE);
                block.getState().update(true);
            }
        }

        return world;
    }

    public World load(String name) {
        World world = Bukkit.getWorld(name);
        if (world != null) return world;

        File directory = Bukkit.getWorldContainer();
        if (!directory.exists()) return null;
        File needle = Arrays.stream(directory.listFiles())
                .filter(file -> file.getName().equals(name))
                .findFirst()
                .orElse(null);
        if (needle == null) return null;
        return create(needle.getName(), false);
    }

    public void teleport(Player player, World world) {
        player.teleport(world.getBlockAt(0, 65, 0).getLocation());
        player.setGameMode(GameMode.CREATIVE);
        player.setFlying(true);
    }

    public void unload(World world) {
        if (WorldManager.PROTECTED.contains(world.getName())) return;
        // a world with players in it cannot be unloaded
        for (Player player : world.getPlayers()) teleport(player, Bukkit.getWorlds().get(0));
        Bukkit.unloadWorld(world, true);
    }

    public void delete(String name) {
        if (WorldManager.PROTECTED.contains(name)) return;

        try {
            FileUtils.deleteDirectory(new File(name + "/"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<File> getWorldFolders() {
        final File directory = Bukkit.getServer().getWorldContainer();
        return Arrays.stream(directory.listFiles())
                .filter(File::isDirectory)
                .map(File::listFiles)
                .flatMap(Stream::of)
                .filter(File::isDirectory)
                .filter(file -> file.getName().equals("data"))
                .map(file -> file.getParentFile())
                .filter(Objects::nonNull)
                .filter(File::isDirectory)
                .collect(Collectors.toList());
    }

    public ItemStack getWorldItem(String name, World world) {
        if (world == null) return new ItemBuilder(Material.PAPER)
                .name(ChatColor.GRAY.toString() + ChatColor.ITALIC + name)
                .lore(
                        ChatColor.GRAY + "This world is currently unloaded.",
                        " ",
                        ChatColor.WHITE + "Left-click" + ChatColor.GRAY + " to load this world.",
                        ChatColor.RED + "Shift-right click" + ChatColor.GRAY + " to delete this world."
                ).build();
        else return new ItemBuilder(Material.GRASS_BLOCK)
                .name(ChatColor.WHITE + name)
                .lore(
                        ChatColor.GRAY + "There are " + ChatColor.WHITE + Lang.number(world.getPlayers().size(), "player") + ChatColor.GRAY + " in this world.",
                        " ",
                        ChatColor.WHITE + "Left-click" + ChatColor.GRAY + " to teleport to this world.",
                        ChatColor.RED + "Shift-right click" + ChatColor.GRAY + " to unload this world."
                ).build();
    }
}