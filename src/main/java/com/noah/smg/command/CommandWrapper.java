package com.noah.smg.command;

import com.google.common.collect.ImmutableList;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class CommandWrapper extends BukkitCommand {

    private PlayerDataManager playerDataManager;
    private Command command;

    public CommandWrapper(PlayerDataManager playerDataManager, Command command) {
        super(command.getName());
        this.playerDataManager = playerDataManager;
        this.command = command;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws IllegalArgumentException {
        if (!(sender instanceof Player)) return ImmutableList.of();

        Player player = (Player) sender;
        PlayerData data = this.playerDataManager.getByPlayer(player);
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
            PlayerData data = this.playerDataManager.getByPlayer(player);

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
