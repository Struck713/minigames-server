package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;

public class ParkourCommand extends Command {

    private List<String> parkours;

    public ParkourCommand() {
        super("parkour", Lang.helpMenu("Parkour",
                "/parkour list",
                "/parkour start <parkour name>",
                "/parkour leave"));
        this.parkours = Arrays.asList("Basic");
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                player.sendMessage(Lang.regMenu("Parkour", "These are the parkour courses:", this.parkours.stream().toArray(String[]::new)));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("leave")) {
                player.sendMessage(Lang.get("Parkour", ChatColor.RED + "You are not in a parkour course!"));
                return CommandReturn.EXIT;
            }
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("start")) {
                String name = args[1];
                if (!this.parkours.contains(name)) {
                    player.sendMessage(Lang.get("Parkour", ChatColor.WHITE + name + ChatColor.RED + " is not a parkour course!"));
                    return CommandReturn.EXIT;
                }
                player.sendMessage(Lang.get("Parkour", ChatColor.WHITE + name + ChatColor.GRAY + " is currently not playable."));
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }
}
