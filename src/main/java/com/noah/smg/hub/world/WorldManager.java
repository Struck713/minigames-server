package com.noah.smg.hub.world;

import com.google.gson.reflect.TypeToken;
import com.noah.smg.Hub;
import com.noah.smg.game.map.MapData;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.util.FileUtil;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorldManager {

    private File backupsDirectory;
    private final File worldsFile;
    private ArrayList<UUID> loadedWorlds;

    public WorldManager(Hub plugin) {
        this.worldsFile = new File("worlds.json");
        this.backupsDirectory = new File(plugin.getDataFolder(), "/backup/worlds/");
        this.loadedWorlds = new ArrayList<>();
        this.loadWorlds();
    }

    public void loadWorlds() {
        if (!this.worldsFile.exists()) return;

        String rawJson = FileUtil.read(this.worldsFile);
        Type listType = new TypeToken<List<String>>(){}.getType();
        List<String> worldList = Hub.GSON.fromJson(rawJson, listType);
        for (String name : worldList) create(name, false);
        for (World world : Bukkit.getWorlds()) {
            UUID uuid = world.getUID();
            if (this.loadedWorlds.contains(uuid)) continue;
            this.loadedWorlds.add(uuid);
        }
    }

    public void saveWorlds() {
        List<String> worldNames = new ArrayList<>();
        for (final UUID uid : this.loadedWorlds) {
            final World world = Bukkit.getWorld(uid);
            worldNames.add(world.getName());
            Bukkit.unloadWorld(world, true);
        }

        String rawJson = Hub.GSON.toJson(worldNames);
        FileUtil.write(rawJson, this.worldsFile);
    }

    public void export(World world) {
        for (Player player : world.getPlayers()) teleport(player, Bukkit.getWorlds().get(0));

        File file = new File(world.getWorldFolder(), "config.json");
        if (!file.exists()) {
            String rawJson = Hub.GSON.toJson(new MapData(
                    world.getName(),
                    "Some description",
                    Arrays.asList("Author 1", "Author 2"),
                    Arrays.asList(new MapPoint(0, 0, 0))));
            FileUtil.write(rawJson, file);
        }

        this.loadedWorlds.remove(world.getUID());
        Bukkit.unloadWorld(world, true);
    }

    public World create(String name, boolean newWorld) {
        WorldCreator creator = new WorldCreator(name);
        creator.generateStructures(false);
        creator.generator(new VoidWorldGenerator());

        World world = creator.createWorld();
        Block block = world.getBlockAt(0, 65, 0);

        if (newWorld) {
            if (block == null || block.getType() == Material.AIR) {
                block.setType(Material.STONE);
                block.getState().update(true);
            }
        }

        this.loadedWorlds.add(world.getUID());
        return world;
    }

    public World load(String name) {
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
        if (!this.loadedWorlds.contains(world.getUID())) {
            player.teleport(player);
            return;
        }

        player.teleport(world.getBlockAt(0, 65, 0).getLocation());
        player.setGameMode(GameMode.CREATIVE);
        player.setFlying(true);
    }

    public void delete(World world) {
        if (!this.loadedWorlds.contains(world.getUID())) return;
        this.loadedWorlds.remove(world.getUID());
        Bukkit.unloadWorld(world, false);
        try {
            FileUtils.deleteDirectory(world.getWorldFolder());
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.saveWorlds();
    }

    public void backup(final World world) {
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
        List<String> worldList =this.loadedWorlds.stream()
                .map(Bukkit::getWorld)
                .map(this::listWorld)
                .collect(Collectors.toList());

        final File directory = Bukkit.getServer().getWorldContainer();
        Arrays.stream(directory.listFiles())
                .filter(File::isDirectory)
                .map(File::listFiles)
                .flatMap(Stream::of)
                .filter(File::isFile)
                .filter(file -> file.getName().equals("level.dat"))
                .map(this::listUnloaded)
                .filter(Objects::nonNull)
                .forEach(worldList::add);

        return worldList;
    }

    private String listWorld(World world) {
        List<String> players = world.getPlayers()
                .stream()
                .map(Player::getName)
                .collect(Collectors.toList());
        return world.getName() + ": " + ChatColor.WHITE + (players.isEmpty() ? "None" : StringUtils.join(players, ", "));
    }

    private String listUnloaded(File levelDat) {
        File folder = levelDat.getParentFile();
        if (folder == null || !folder.isDirectory()) return null;
        return ChatColor.ITALIC + folder.getName();
    }

}
