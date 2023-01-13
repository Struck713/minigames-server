package com.noah.smg.command;

import com.noah.smg.hub.log.LogData;
import com.noah.smg.hub.log.LogManager;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CommandListener implements Listener {

    private List<Command> commands;
    private PlayerDataManager playerManager;
    private LogManager logManager;

    public CommandListener(final PlayerDataManager playerManager, LogManager logManager) {
        this.commands = new ArrayList<>();
        this.playerManager = playerManager;
        this.logManager = logManager;
    }

    public void register(final Command command) {
        this.commands.add(command);
    }

    @EventHandler
    public void onCommand(final PlayerCommandPreprocessEvent event) {

        final Player player = event.getPlayer();
        final PlayerData cp = this.playerManager.getByPlayer(player);

        final String string = event.getMessage();
        logManager.log(new LogData(cp.getUUID(), new Date(), string)); // log command

        final int index = string.indexOf(32);
        String command = string.substring(1);
        String[] args = new String[0];
        if (index > 0) {
            command = string.substring(1, index);
            args = string.substring(index + 1).split(" ");
        }

        for (final Command value : this.commands) {
            String currentCommand = value.getCommand();
            if (currentCommand.equalsIgnoreCase(command) || checkAliases(value, command)) {
                if (value.getPermissionLevel() > cp.getRank().getPower()) {
                    event.setCancelled(false);
                    return;
                }
                final CommandReturn cr = value.execute(cp, command, args);
                if (cr == CommandReturn.EXIT) {
                    event.setCancelled(true);
                    break;
                }
                if (cr == CommandReturn.HELP) {
                    player.sendMessage(value.getHelpMenu());
                    event.setCancelled(true);
                    break;
                }
                break;
            }
        }
    }

    public boolean checkAliases(Command command, String value) {
        for (String alias : command.getAliases()) {
            if (alias.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }


}
