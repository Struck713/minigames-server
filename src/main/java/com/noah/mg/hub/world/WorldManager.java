package com.noah.mg.hub.world;

import com.google.gson.reflect.TypeToken;
import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.util.FileUtil;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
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
//            String rawJson = Hub.GSON.toJson(new MapData(
//                    world.getName(),
//                    "Some description",
//                    Arrays.asList("Author 1", "Author 2"),
//                    Collections.singletonList(new MapPoint(0, 0, 0))));
//            FileUtil.write(rawJson, file);
        }

        this.unload(world);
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
                        ChatColor.WHITE + "Middle click" + ChatColor.GRAY + " to export this world.",
                        ChatColor.RED + "Shift-right click" + ChatColor.GRAY + " to unload this world."
                ).build();
    }
}