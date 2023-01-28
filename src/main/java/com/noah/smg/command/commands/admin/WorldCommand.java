package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.hub.world.WorldManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;

public class WorldCommand extends Command {
    private WorldManager worldManager;

    public WorldCommand(final WorldManager worldManager) {
        super("world", RankData.BUILDER.getPower(), Lang.helpMenu("WorldManager",
                "/world list",
                "/world create <name>",
                "/world load <name>",
                "/world delete <name>",
                "/world tp <name>",
                "/world backup <name>",
                "/world export <name>",
                "/world edit <name>"));
        this.worldManager = worldManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                player.sendMessage(Lang.regMenu(
                        "WorldManager",
                        "Listing worlds (unloaded worlds are in " + ChatColor.ITALIC + "italics" + ChatColor.RESET + ChatColor.GRAY + "):",
                        this.worldManager.listWorlds()));

                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("export")) {
                World world = player.toBukkit().getWorld();
                if (world == null) {
                    player.sendMessage(Lang.wrong("WorldManager","You're not in a world!"));
                    return CommandReturn.EXIT;
                }
                player.sendMessage(Lang.get("WorldManager", "Exporting world.."));
                worldManager.export(world);
                player.sendMessage(Lang.get("WorldManager", "Exported the world, %s, and generated a %s.", world.getName(), "config.json"));
                return CommandReturn.EXIT;
            }
        }
        if (args.length == 2) {
            final String name = args[1];
            if (args[0].equalsIgnoreCase("create")) {
                this.worldManager.create(args[1], true);
                player.sendMessage(Lang.get("WorldManager", "Created world with name: %s", name));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("load")) {
                World world = this.worldManager.load(name);
                if (world == null) {
                    player.sendMessage(Lang.wrong("WorldManager", "The world, %s, does not exist.", name));
                    return CommandReturn.EXIT;
                }
                player.sendMessage(Lang.get("WorldManager", "Loaded the world, %s.", name));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("delete")) {
                final World world = Bukkit.getWorld(name);
                if (world == null) {
                    player.sendMessage(Lang.wrong("WorldManager", "The world, %s, does not exist.", name));
                    return CommandReturn.EXIT;
                }
                this.worldManager.delete(world);
                player.sendMessage(Lang.get("WorldManager", "Removed the world, %s.", world.getName()));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("tp")) {
                final World world = Bukkit.getWorld(args[1]);
                if (world == null) {
                    player.sendMessage(Lang.wrong("WorldManager", "The world, %s, does not exist.", name));
                    return CommandReturn.EXIT;
                }
                this.worldManager.teleport(player.toBukkit(), world);
                player.sendMessage(Lang.get("WorldManager", "Teleported to %s.", name));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("backup")) {
                final World world = Bukkit.getWorld(args[1]);
                if (world == null) {
                    player.sendMessage(Lang.wrong("WorldManager", "The world, %s, does not exist.", name));
                    return CommandReturn.EXIT;
                }
                this.worldManager.backup(world);
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("export")) {
                final World world = Bukkit.getWorld(args[1]);
                if (world == null) {
                    player.sendMessage(Lang.wrong("WorldManager", "The world, %s, does not exist.", name));
                    return CommandReturn.EXIT;
                }
                player.sendMessage(Lang.get("WorldManager", "Exporting world.."));
                worldManager.export(world);
                player.sendMessage(Lang.get("WorldManager", "Exported the world, %s, and generated a %s.", world.getName(), "config.json"));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("edit")) {
                player.sendMessage(Lang.get("WorldManager", "Loading map.."));
                if (worldManager.edit(name)) {
                    player.sendMessage(Lang.wrong("WorldManager", "That map doesn't exist."));
                    return CommandReturn.EXIT;
                }
                player.sendMessage(Lang.get("WorldManager", "Imported the world, %s, for editing.", name));
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }
}
