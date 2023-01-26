package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class HelpCommand extends Command {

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
        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.sendMessage(this.helpMenu);
        return CommandReturn.EXIT;
    }

}
