package com.noah.smg.command;

import com.google.common.collect.ImmutableList;
import com.noah.smg.Hub;
import com.noah.smg.hub.log.LogData;
import com.noah.smg.hub.log.LogManager;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class CommandManager implements Listener {

    private static final String LABEL = "hub";

    private Hub plugin;
    private List<Command> commands;
    private PlayerDataManager playerManager;
    private LogManager logManager;

    public CommandManager(Hub plugin, PlayerDataManager playerManager, LogManager logManager) {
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
        int colon = name.indexOf(':');
        return this.commands.stream()
                .filter(command -> command.getName().equalsIgnoreCase(colon == -1 ? name : name.substring(colon)))
                .findFirst()
                .orElse(null);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSend(PlayerCommandSendEvent event) {
        Player player = event.getPlayer();
        PlayerData data = playerManager.getByPlayer(player);

        event.getCommands().removeIf(filter -> {
            Command command = this.get(filter);
            if (command == null) return false;
            return data.getRank().getPower() < command.getPermissionLevel();
        });
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        PlayerData data = playerManager.getByPlayer(player);
        String string = event.getMessage();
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
