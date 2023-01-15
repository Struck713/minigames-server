package com.noah.smg.command;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public abstract class Command {

    private String name;
    private List<String> aliases;
    private int permissionLevel;
    private String helpMenu;

    public Command(String name, List<String> aliases, int permissionLevel, String helpMenu) {
        this.name = name;
        this.aliases = aliases;
        this.permissionLevel = permissionLevel;
        this.helpMenu = helpMenu;
    }

    public Command(String name, int permissionLevel, String helpMenu) {
        this(name, new ArrayList<>(), permissionLevel, helpMenu);
    }

    public Command(String name, String helpMenu) {
        this(name, 0, helpMenu);
    }

    public Command(String name) {
        this(name, 0, Lang.get("Help", "Sorry. It appears that " + ChatColor.WHITE + "/" + name + ChatColor.GRAY + " has no help menu."));
    }

    public abstract CommandReturn execute(PlayerData data, String[] args);

    public List<String> tabComplete(PlayerData data, String args[]) {
        return ImmutableList.of();
    };

    public CommandReturn executeConsole(CommandSender sender, String[] args) {
        sender.sendMessage(ChatColor.RED + "This command cannot be executed from console!");
        return CommandReturn.EXIT;
    }

}
