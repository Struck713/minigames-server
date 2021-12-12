package com.noah.smg.command;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import com.noah.smg.player.manager.chat.ChatManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.ArrayList;
import java.util.List;

public class CommandListener implements Listener {

    private List<Command> commands;
    private PlayerManager playerManager;
    private ChatManager chatManager;

    public CommandListener(final PlayerManager playerManager, ChatManager chatManager) {
        this.commands = new ArrayList<>();
        this.playerManager = playerManager;
        this.chatManager = chatManager;
    }

    public void register(final Command command) {
        this.commands.add(command);
    }

    @EventHandler
    public void onCommand(final PlayerCommandPreprocessEvent event) {

        final Player player = event.getPlayer();
        final ConnectedPlayer cp = this.playerManager.getByPlayer(player);

        final String string = event.getMessage();
        chatManager.log(cp.getUUID(), System.currentTimeMillis(), string); // log command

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
