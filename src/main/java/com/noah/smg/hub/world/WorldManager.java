package com.noah.smg.hub.world;

import com.google.gson.reflect.TypeToken;
import com.noah.smg.Hub;
import com.noah.smg.game.map.MapData;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.util.FileUtil;
import com.noah.smg.util.Lang;
import com.noah.smg.ServerConstants;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorldManager {

    private static final List<String> PROTECTED = Arrays.asList("world", "world_gamelobby");

    private File backupsDirectory;
    private final File worldsFile;

    public WorldManager(Hub plugin) {
        this.worldsFile = new File("worlds.json");
        this.backupsDirectory = new File(plugin.getDataFolder(), "/backup/worlds/");
        this.loadWorlds();
    }

    public void loadWorlds() {
        if (!this.worldsFile.exists()) return;

        String rawJson = FileUtil.read(this.worldsFile);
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

        String rawJson = Hub.GSON.toJson(worldNames);
        FileUtil.write(rawJson, this.worldsFile);
    }

    public void export(World world) {
        if (WorldManager.PROTECTED.contains(world.getName())) return;

        for (Player player : world.getPlayers()) teleport(player, Bukkit.getWorlds().get(0));
        File file = new File(world.getWorldFolder(), "config.json");
        if (!file.exists()) {
            String rawJson = Hub.GSON.toJson(new MapData(
                    world.getName(),
                    "Some description",
                    Arrays.asList("Author 1", "Author 2"),
                    Collections.singletonList(new MapPoint(0, 0, 0))));
            FileUtil.write(rawJson, file);
        }

        Bukkit.unloadWorld(world, true);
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

    public void delete(World world) {
        if (WorldManager.PROTECTED.contains(world.getName())) return;

        Bukkit.unloadWorld(world, false);
        try {
            FileUtils.deleteDirectory(world.getWorldFolder());
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.saveWorlds();
    }

    public void backup(final World world) {
        if (WorldManager.PROTECTED.contains(world.getName())) return;

        this.sendWorldMessage(world, "Backing up world...");
        final File folder = new File(this.backupsDirectory, world.getName() + "/");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        try {
            FileUtils.copyDirectory(world.getWorldFolder(), folder);
        } catch (IOException e) {
            this.sendWorldMessage(world, ChatColor.RED + "Failed to backup world.");
            System.out.println("Failed to backup world: " + world.getName());
            e.printStackTrace();
        }

        this.sendWorldMessage(world, ChatColor.GREEN + "Complete!");
    }

    public boolean edit(String name) {
        File found = searchMaps(ServerConstants.MAP_DIRECTORY, name);
        if (found == null) return false;

        try {
            FileUtils.copyDirectory(found, Bukkit.getWorldContainer());
        } catch (IOException e) {
            e.printStackTrace();
        }

        create(found.getName(), false);
        return true;
    }

    public File searchMaps(File directory, String mapName) {
        if (!(directory.exists() && directory.isDirectory())) return null;
        return Arrays.stream(directory.listFiles())
                .filter(File::isDirectory)
                .filter(file -> file.getName().equals(mapName))
                .findFirst()
                .orElse(null);
    }

    public void sendWorldMessage(World world, String message) {
        world.getPlayers().forEach(player -> player.sendMessage(Lang.get("WorldManager", message)));
    }

    public List<String> listWorlds() {
        final File directory = Bukkit.getServer().getWorldContainer();
        List<String> worldList = Arrays.stream(directory.listFiles())
                .filter(File::isDirectory)
                .map(File::listFiles)
                .flatMap(Stream::of)
                .filter(File::isFile)
                .filter(file -> file.getName().equals("level.dat"))
                .map(this::listWorld)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return worldList;
    }

    private String listWorld(File levelDat) {
        File folder = levelDat.getParentFile();
        if (folder == null || !folder.isDirectory()) return null;

        String name = folder.getName();
        World world = Bukkit.getWorld(name);
        if (world == null) return ChatColor.ITALIC + folder.getName();
        List<String> players = world.getPlayers()
                .stream()
                .map(Player::getName)
                .collect(Collectors.toList());
        return world.getName() + ": " + ChatColor.WHITE + (players.isEmpty() ? "None" : StringUtils.join(players, ", "));
    }

}