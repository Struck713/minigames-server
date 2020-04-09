package com.noah.smg.hub.world;

import com.noah.smg.util.Lang;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;

import java.io.*;
import java.util.ArrayList;
import java.util.UUID;

public class WorldManager {
    final File BACKUPS;
    private final File file;
    private ArrayList<UUID> loadedWorlds;

    public WorldManager() {
        this.file = new File("world.txt");
        this.BACKUPS = new File("plugins/Hub/backup/worlds/");
        this.loadedWorlds = new ArrayList<UUID>();
        this.loadWorlds();
    }

    public void loadWorlds() {
        if (!this.file.exists()) {
            try {
                this.file.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        try {
            final BufferedReader reader = new BufferedReader(new FileReader(this.file));
            String line;
            while ((line = reader.readLine()) != null) {
                this.createWorld(line, false);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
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
        if (!this.file.exists()) {
            try {
                this.file.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        try {
            final BufferedWriter writer = new BufferedWriter(new FileWriter(this.file));
            for (final UUID uid : this.loadedWorlds) {
                final World world = Bukkit.getWorld(uid);
                writer.write(world.getName());
                writer.newLine();
                Bukkit.unloadWorld(world, true);
            }
            writer.flush();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public World createWorld(final String name, final boolean save) {
        final WorldCreator creator = new WorldCreator(name);
        creator.generateStructures(false);
        creator.generator((ChunkGenerator) new VoidWorldGenerator());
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
        player.teleport((Entity) player);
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
