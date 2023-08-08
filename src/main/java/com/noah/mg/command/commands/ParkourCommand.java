package com.noah.mg.command.commands;

import com.google.common.collect.ImmutableList;
import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.hub.parkour.Parkour;
import com.noah.mg.hub.parkour.ParkourManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.util.Arrays;
import java.util.List;

public class ParkourCommand extends Command {

    private ParkourManager parkourManager;

    public ParkourCommand(ParkourManager parkourManager) {
        super("parkour", Lang.helpMenu("Parkour",
                "/parkour list",
                "/parkour join <parkour name>",
                "/parkour leave"));
        this.parkourManager = parkourManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        if (player.isGame()) {
            player.sendMessage(Lang.wrong("Parkour", "You cannot use this command while in the game lobby. Use %s to get back to the Hub.", "/hub"));
            return CommandReturn.EXIT;
        }

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                player.sendMessage(Lang.regMenu("Parkour", "These are the parkour courses:", this.parkourManager.getNames()));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("leave")) {
                Parkour parkour = player.getParkour();
                if (parkour == null) {
                    player.sendMessage(Lang.wrong("Parkour", "You are not in a parkour course!"));
                    return CommandReturn.EXIT;
                }

                player.setParkour(null);
                player.teleport(ServerConstants.getSpawnLocation());
                player.sendMessage(Lang.get("Parkour", "You left %s.", parkour.getName()));
                return CommandReturn.EXIT;
            }
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("join")) {
                if (player.getParkour() != null) {
                    player.sendMessage(Lang.wrong("Parkour", "You must leave your parkour before starting another!"));
                    return CommandReturn.EXIT;
                }

                String name = args[1];
                Parkour parkour = this.parkourManager.find(name);
                if (parkour == null) {
                    player.sendMessage(Lang.wrong("Parkour", "%s is not a parkour course!", name));
                    return CommandReturn.EXIT;
                }

                World hubWorld = Bukkit.getWorld(ServerConstants.HUB_WORLD);
                player.toBukkit().teleport(parkour.getSpawn(hubWorld));
                player.setParkour(parkour);
                player.setParkourCheckpoint(0);
                player.sendMessage(Lang.get("Parkour", "Joined the parkour, %s.", name));
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(SlimePlayer data, String[] args) {
        if (args.length == 1) return Arrays.asList("list", "join", "leave");
        if (args.length == 2) return this.parkourManager.getNames();
        return ImmutableList.of();
    }
}
