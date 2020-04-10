package com.noah.smg.hub.world;

import com.noah.smg.util.Lang;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class WorldManager {
    final File BACKUPS;
    private final File file;
    private ArrayList<UUID> loadedWorlds;

    public WorldManager() {
        this.file = new File("world.yml");
        this.BACKUPS = new File("plugins/Hub/backup/worlds/");
        this.loadedWorlds = new ArrayList<>();

        this.loadWorlds();
    }

    public void loadWorlds() {
        if (!this.file.exists()) {
            return;
        }
        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(file);
        List<String> worldList = configuration.getStringList("worlds");
        for (String name : worldList) {
            this.createWorld(name, false);
        }
        for (final World world : Bukkit.getWorlds()) {
            final UUID uuid = world.getUID();
            if (this.loadedWorlds.contains(uuid)) {
                continue;
            }
            this.loadedWorlds.add(uuid);
        }
    }

    public void saveWorlds() {
        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(file);
        List<String> worldNames = new ArrayList<>();
        for (final UUID uid : this.loadedWorlds) {
            final World world = Bukkit.getWorld(uid);
            worldNames.add(world.getName());
            Bukkit.unloadWorld(world, true);
        }
        configuration.set("worlds", worldNames);
        try {
            configuration.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void export(World world) {
        for (Player player : world.getPlayers()) {
            //teleport away to default world
            teleportToWorld(player, Bukkit.getWorlds().get(0));
        }
        File file = new File(world.getWorldFolder(), "config.yml");
        if (!file.exists()) {
            YamlConfiguration configuration = YamlConfiguration.loadConfiguration(file);
            configuration.set("name", "Name");
            configuration.set("author", Arrays.asList("Author1", "Author2"));
            configuration.set("description", "Description");
            configuration.set("points", "[]");
            try {
                configuration.save(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        Bukkit.unloadWorld(world, true);
    }

    public World createWorld(final String name, final boolean save) {
        final WorldCreator creator = new WorldCreator(name);
        creator.generateStructures(false);
        creator.generator(new VoidWorldGenerator());
        final World world = creator.createWorld();
        world.getBlockAt(0, 65, 0).setType(Material.STONE);
        this.loadedWorlds.add(world.getUID());
        if (save) {
            this.saveWorlds();
        }
        return world;
    }

    public void teleportToWorld(final Player player, final World world) {
        if (this.loadedWorlds.contains(world.getUID())) {
            player.teleport(world.getBlockAt(0, 65, 0).getLocation());
            player.setGameMode(GameMode.CREATIVE);
            player.setFlying(true);
            return;
        }
        player.teleport( player);
    }

    public void deleteWorld(final World world) {
        if (this.loadedWorlds.contains(world.getUID())) {
            Bukkit.unloadWorld(world, false);
            try {
                FileUtils.deleteDirectory(world.getWorldFolder());
            } catch (Exception e) {
                e.printStackTrace();
            }
            this.saveWorlds();
        }
    }

    public void backup(final World world) {
        this.sendWorldMessage(world, "Backing up world...");
        final File folder = new File(this.BACKUPS, world.getName() + "/");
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

    public String[] listWorlds() {
        final String[] nameList = new String[this.loadedWorlds.size()];
        int i = 0;
        for (final UUID uuid : this.loadedWorlds) {
            final String name = Bukkit.getWorld(uuid).getName();
            nameList[i] = name;
            ++i;
        }
        return nameList;
    }

    public void sendWorldMessage(final World world, final String message) {
        for (final Player player : world.getPlayers()) {
            player.sendMessage(Lang.get("WorldManager", message));
        }
    }
}
