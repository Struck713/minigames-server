package com.noah.mg.command;

import com.noah.mg.Hub;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CommandManager implements Listener {

    private static final String LABEL = "hub";

    private Hub plugin;
    private List<Command> commands;
    private PlayerManager playerManager;
    private LogManager logManager;

    public CommandManager(Hub plugin, PlayerManager playerManager, LogManager logManager) {
        this.plugin = plugin;
        this.commands = new ArrayList<>();
        this.playerManager = playerManager;
        this.logManager = logManager;
    }

    public void register(Command command) {
        final CommandMap commandMap = this.getCommandMap();
        commandMap.register(CommandManager.LABEL, new CommandWrapper(this.playerManager, command));
        this.commands.add(command);
    }

    public Command get(String name) {
        return CommandLookup.find(this.commands, name, CommandManager.LABEL).orElse(null);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSend(PlayerCommandSendEvent event) {
        Player player = event.getPlayer();
        SlimePlayer data = playerManager.getByPlayer(player);
        if (data == null) return;

        event.getCommands().removeIf(filter -> {
            // A label we share with another plugin or the server may be registered to theirs.
            if (!(this.getCommandMap().getCommand(filter) instanceof CommandWrapper)) return false;
            Command command = this.get(filter);
            if (command == null) return false;
            return data.getRank().getPower() < command.getPermissionLevel();
        });
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        SlimePlayer data = playerManager.getByPlayer(player);
        String string = event.getMessage();

//        this.playerManager.sendFlaggedMessage(
//                PlayerData.Flags.ADMIN_COMMANDS,
//                "Chat",
//                ChatColor.WHITE + data.getName() + ChatColor.GRAY + " used the command: " + ChatColor.WHITE + string,
//                Arrays.asList(data));
        this.logManager.log(new LogData(data.getUUID(), new Date(), string)); // log command
    }

    private CommandMap cachedCommandMap;

    private CommandMap getCommandMap() {
        if (this.cachedCommandMap == null) {
            try {
                final Server server = Bukkit.getServer();
                Field commandMapField = server.getClass().getDeclaredField("commandMap");
                commandMapField.setAccessible(true);

                this.cachedCommandMap = (CommandMap) commandMapField.get(server);
            } catch (NoSuchFieldException e) {
                System.out.println("Failed to find field for command map: " + e.getMessage());
            } catch (IllegalAccessException e) {
                System.out.println("Failed to access field for command map: " + e.getMessage());
            }
        }
        return this.cachedCommandMap;
    }

}
