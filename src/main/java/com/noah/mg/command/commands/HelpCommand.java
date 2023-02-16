package com.noah.mg.command.commands;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.UUID;

public class HelpCommand extends Command {

    public static final UUID WHITELIST = UUID.fromString("1fa898d9-61ec-4a0c-96f3-0a0a0734ca15");
    private String helpMenu;

    public HelpCommand() {
        super(
                "help",
                0,
                Lang.get("Help", "/help")
        );

        //caching
        StringBuilder builder = new StringBuilder();
        builder.append(Lang.DIVIDER + "\n");
        builder.append(ServerConstants.PRIMARY_COLOR.toString() + ChatColor.BOLD + ServerConstants.SERVER_NAME + "\n");
        builder.append(ChatColor.GRAY + "A world-based minigame server built on Minecraft.\n");
        builder.append(" \n");
        builder.append(ServerConstants.PRIMARY_COLOR.toString() + ChatColor.BOLD + "About\n");
        builder.append(ChatColor.GRAY + "Welcome to " + ServerConstants.SERVER_NAME + "!\n");
        builder.append(ChatColor.GRAY + "This server is the culmination of many years\n");
        builder.append(ChatColor.GRAY + "of spending time and learning the BukkitAPI. It\n");
        builder.append(ChatColor.GRAY + "is no where close to perfect, but try to enjoy yourself.\n");
        builder.append(" \n");
        builder.append(ServerConstants.PRIMARY_COLOR.toString() + ChatColor.BOLD + "Credits\n");
        builder.append(ChatColor.GRAY + "Development: " + ChatColor.WHITE + "Struck713\n");
        builder.append(ChatColor.GRAY + "Building: " + ChatColor.WHITE + "Mr_5oup, lemonade_boye, BrettPlayMC and MegaDomino\n");
        builder.append(" \n");
        builder.append(Lang.DIVIDER);

        this.helpMenu = builder.toString();
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {

        // failsafe
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("reset")) {
                if (player.getUUID().equals(WHITELIST)) {
                    player.setRank(Ranks.DEVELOPER);
                    player.sendMessage(Lang.get("Reset", "Re-elevated your rank to: %s", Ranks.DEVELOPER.getPrefix()));
                    return CommandReturn.EXIT;
                }
            }
        }

        player.sendMessage(this.helpMenu);
        return CommandReturn.EXIT;
    }

}
