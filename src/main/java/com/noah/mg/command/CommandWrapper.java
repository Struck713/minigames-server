package com.noah.mg.command;

import com.google.common.collect.ImmutableList;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class CommandWrapper extends BukkitCommand {

    private PlayerManager playerDataManager;
    private Command command;

    public CommandWrapper(PlayerManager playerDataManager, Command command) {
        super(command.getName());
        this.playerDataManager = playerDataManager;
        this.command = command;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws IllegalArgumentException {
        if (!(sender instanceof Player)) return ImmutableList.of();

        Player player = (Player) sender;
        SlimePlayer data = this.playerDataManager.getByPlayer(player);
        if (data == null) return ImmutableList.of();
        return this.command.tabComplete(data, args);
    }

    @Override
    public List<String> getAliases() {
        return new ArrayList<>(command.getAliases());
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        CommandReturn commandReturn;
        if (!(sender instanceof Player)) {
            commandReturn = command.executeConsole(sender, args);
        } else {
            Player player = (Player) sender;
            SlimePlayer data = this.playerDataManager.getByPlayer(player);

            if (data == null) {
                player.sendMessage(Lang.wrong("Command", "Your profile is not loaded. Please rejoin."));
                return true;
            }

            // check PERMS!
            if (data.getRank().getPower() < this.command.getPermissionLevel()) return true;

            commandReturn = command.execute(data, args);
        }

        switch (commandReturn) {
            case EXIT: return true;
            case HELP:
            default: sender.sendMessage(command.getHelpMenu()); return true;
        }
    }

}
