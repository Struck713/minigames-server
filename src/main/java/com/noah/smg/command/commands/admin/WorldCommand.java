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
import org.bukkit.entity.Player;

public class WorldCommand extends Command {
    private WorldManager worldManager;

    public WorldCommand(final WorldManager worldManager) {
        super("world", RankData.ADMIN.getPower(), Lang.helpMenu("WorldManager",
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
    public CommandReturn execute(final PlayerData player, final String command, final String[] args) {
        final Player bukkitPlayer = player.getPlayer();
        if (!command.equalsIgnoreCase("world")) {
            return CommandReturn.EXIT;
        }
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                bukkitPlayer.sendMessage(Lang.regMenu("WorldManager", "Listing worlds:", this.worldManager.listWorlds()));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("export")) {
                World world = bukkitPlayer.getWorld();
                if (world == null) {
                    bukkitPlayer.sendMessage(Lang.get("WorldManager", ChatColor.RED + "You're not in a world!"));
                    return CommandReturn.EXIT;
                }
                bukkitPlayer.sendMessage(Lang.get("WorldManager", "Exporting world.."));
                worldManager.export(world);
                bukkitPlayer.sendMessage("Exported the world, " + ChatColor.WHITE + world.getName() + ChatColor.GRAY + " and generated a " + ChatColor.WHITE + "config.yml" + ChatColor.GRAY + ".");
                return CommandReturn.EXIT;
            }
        }
        if (args.length == 2) {
            final String name = args[1];
            if (args[0].equalsIgnoreCase("create")) {
                this.worldManager.create(args[1], false);
                bukkitPlayer.sendMessage(Lang.get("WorldManager", "Created world with name, " + ChatColor.WHITE + name + ChatColor.GRAY + "."));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("load")) {
                World world = this.worldManager.load(args[1], false);
                if (world == null) {
                    bukkitPlayer.sendMessage(Lang.get("WorldManager", ChatColor.RED + "World does not exist."));
                    return CommandReturn.EXIT;
                }
                bukkitPlayer.sendMessage(Lang.get("WorldManager", "Loaded the world, " + ChatColor.WHITE + name + ChatColor.GRAY + "."));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("delete")) {
                final World world = Bukkit.getWorld(args[1]);
                if (world == null) {
                    bukkitPlayer.sendMessage(Lang.get("WorldManager", ChatColor.RED + "World does not exist."));
                    return CommandReturn.EXIT;
                }
                this.worldManager.delete(world);
                bukkitPlayer.sendMessage(Lang.get("WorldManager", "Removed the world, " + ChatColor.WHITE + name + ChatColor.GRAY + "."));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("tp")) {
                final World world = Bukkit.getWorld(args[1]);
                if (world == null) {
                    bukkitPlayer.sendMessage(Lang.get("WorldManager", ChatColor.RED + "World does not exist."));
                    return CommandReturn.EXIT;
                }
                this.worldManager.teleport(bukkitPlayer, world);
                bukkitPlayer.sendMessage(Lang.get("WorldManager", "Teleported to: " + ChatColor.WHITE + name + ChatColor.GRAY + "."));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("backup")) {
                final World world = Bukkit.getWorld(args[1]);
                if (world == null) {
                    bukkitPlayer.sendMessage(Lang.get("WorldManager", ChatColor.RED + "World does not exist."));
                    return CommandReturn.EXIT;
                }
                this.worldManager.backup(world);
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("export")) {
                final World world = Bukkit.getWorld(args[1]);
                if (world == null) {
                    bukkitPlayer.sendMessage(Lang.get("WorldManager", ChatColor.RED + "World does not exist."));
                    return CommandReturn.EXIT;
                }
                bukkitPlayer.sendMessage(Lang.get("WorldManager", "Exporting world.."));
                worldManager.export(world);
                bukkitPlayer.sendMessage("Exported the world, " + ChatColor.WHITE + world.getName() + ChatColor.GRAY + " and generated a " + ChatColor.WHITE + "config.yml" + ChatColor.GRAY + ".");
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("edit")) {
                bukkitPlayer.sendMessage(Lang.get("WorldManager", "Loading map.."));
                if (worldManager.edit(args[1])) {
                    bukkitPlayer.sendMessage(Lang.get("WorldManager", ChatColor.RED + "That map doesn't exist."));
                    return CommandReturn.EXIT;
                }
                bukkitPlayer.sendMessage("Imported the world, " + ChatColor.WHITE + args[0] + ChatColor.GRAY + " for editing.");
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }
}
