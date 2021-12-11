package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class HelpCommand extends Command {

    private String helpMenu;

    public HelpCommand() {
        super("help", Lang.get("Help", "/help"));
        //remove all attempts to check plugins
        this.setAliases("pl", "bukkit:pl", "plugins", "bukkit:plugins", "help", "bukkit:help", "minecraft:help");

        //caching
        StringBuilder builder = new StringBuilder();
        builder.append(Lang.DIVIDER + "\n");
        builder.append(ChatColor.YELLOW.toString() + ChatColor.BOLD + "Struck's Minigames\n");
        builder.append(ChatColor.GRAY + "A world-based minigame server built on Minecraft.\n");
        builder.append(" \n");
        builder.append(ChatColor.YELLOW.toString() + ChatColor.BOLD + "About\n");
        builder.append(ChatColor.GRAY + "Welcome to Struck's Minigames!\n");
        builder.append(ChatColor.GRAY + "This server is the culmination of many years\n");
        builder.append(ChatColor.GRAY + "of spending time and learning the BukkitAPI. It\n");
        builder.append(ChatColor.GRAY + "is no where close to perfect, but try to enjoy yourself.\n");
        builder.append(" \n");
        builder.append(ChatColor.YELLOW.toString() + ChatColor.BOLD + "Credits\n");
        builder.append(ChatColor.GRAY + "Development: " + ChatColor.WHITE + "Struck713\n");
        builder.append(ChatColor.GRAY + "Building: " + ChatColor.WHITE + "TheChog\n");
        builder.append(" \n");
        builder.append(ChatColor.GRAY + "Maybe I will add more to this menu later. :)\n");
        builder.append(Lang.DIVIDER);

        this.helpMenu = builder.toString();
    }

    @Override
    public CommandReturn execute(ConnectedPlayer player, String command, String[] args) {
        Player bukkitPlayer = player.getPlayer();
        bukkitPlayer.sendMessage(this.helpMenu);
        return CommandReturn.EXIT;
    }

}
