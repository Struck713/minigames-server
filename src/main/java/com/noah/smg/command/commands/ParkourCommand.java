package com.noah.smg.command.commands;

import com.google.common.collect.ImmutableList;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.hub.parkour.Parkour;
import com.noah.smg.hub.parkour.ParkourManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.util.*;

public class ParkourCommand extends Command {

    private ParkourManager parkourManager;

    public ParkourCommand(ParkourManager parkourManager) {
        super("parkour", Lang.helpMenu("Parkour",
                "/parkour list",
                "/parkour start <parkour name>",
                "/parkour leave"));
        this.parkourManager = parkourManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        if (player.getFlag(PlayerData.Flags.GAME)) {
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
                player.sendMessage(Lang.get("Parkour", "You left %s.", parkour.getName()));
                return CommandReturn.EXIT;
            }
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("start")) {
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
                player.toBukkit().teleport(parkour.getLocation(hubWorld));
                player.setParkour(parkour);
                player.sendMessage(Lang.get("Parkour", "Joined the parkour, %s.", name));
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(PlayerData data, String[] args) {
        if (args.length == 1) return Arrays.asList("list", "start", "leave");
        if (args.length == 2) return this.parkourManager.getNames();
        return ImmutableList.of();
    }
}
