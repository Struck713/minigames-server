package com.noah.mg.player.log;

import com.google.common.collect.ImmutableList;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.database.LogRepository.LogQuery;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.player.PlayerUtil;
import org.apache.commons.lang.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

public class LogCommand extends Command {

    private LogManager logManager;
    private UUIDManager uuidManager;

    public LogCommand(LogManager logManager, UUIDManager uuidManager) {
        super("log", SlimeRank.ADMIN.getPower(),
                Lang.helpMenu("Log",
                        "/log <name|uuid> <date>",
                              "/log <name|uuid> <message>",
                              "/log queue",
                              "/log force"));
        this.logManager = logManager;
        this.uuidManager = uuidManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("queue")) {
                player.sendMessage(Lang.important("Log", "Showing current message queue.."));
                display(player, this.logManager.getQueue().stream().collect(Collectors.toList()));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("force")) {
                player.sendMessage(Lang.important("Log", "Forced %s messages to the database.", Integer.toString(this.logManager.getQueue().size())));
                this.logManager.force();
                return CommandReturn.EXIT;
            }
        }

        if (args.length >= 2) {

            String argument = args[0];
            boolean byUuid = UUIDManager.UUID_PATTERN.matcher(argument).matches();
            Runnable failed = () -> player.sendMessage(Lang.important("Log", "Could not look up %s.", argument));
            if (byUuid) {
                UUID uuid = UUID.fromString(argument);
                this.uuidManager.findName(uuid).then(name -> this.search(player, uuid, name, args), failed);
            } else {
                this.uuidManager.findStoredUuid(argument).then(uuid -> this.search(player, uuid, argument, args), failed);
            }

            return CommandReturn.EXIT;
        }

        return CommandReturn.HELP;
    }

    private void search(SlimePlayer player, UUID uuid, String name, String[] args) {
        if (uuid == null) {
            player.sendMessage(Lang.important("Log", "Player with the name, %s, could not be found.", args[0]));
            return;
        }

        if (name == null) {
            player.sendMessage(Lang.important("Log", "Player with the UUID, %s, could not be found.", uuid.toString()));
            return;
        }

        Map<String, String> flags = LogSearchFlags.read(StringUtils.join(args, ' ', 1, args.length));
        LogQuery query;
        try {
            query = LogSearchFlags.toQuery(uuid, flags);
        } catch (IllegalArgumentException exception) {
            player.sendMessage(Lang.important("Log", "%s", exception.getMessage()));
            return;
        }
        player.sendMessage(Lang.important("Log", "Using flags %s..", "[" + StringUtils.join(flags.entrySet(), ", ") + "]"));
        player.sendMessage(Lang.important("Log", "Loading messages for %s (%s)..", name, uuid.toString()));
        player.sendMessage(Lang.important("Log", "Opening thread..", name, uuid.toString()));
        this.logManager.search(query).then(
                datas -> this.display(player, datas),
                () -> player.sendMessage(Lang.important("Log", "The search failed.")));
    }

    @Override
    public List<String> tabComplete(SlimePlayer data, String[] args) {
        if (args.length == 1) {
            List<String> online = PlayerUtil.getOnlinePlayersNames();
            online.addAll(Arrays.asList("force", "queue"));
            return online;
        }
        return ImmutableList.of();
    }

    private void display(SlimePlayer player, List<LogData> datas) {
        Set<UUID> uuids = datas.stream().map(LogData::getUUID).collect(Collectors.toSet());
        this.uuidManager.findNames(uuids).then(
                names -> this.list(player, datas, names),
                () -> player.sendMessage(Lang.important("Log", "Could not list the messages.")));
    }

    private void list(SlimePlayer player, List<LogData> datas, Map<UUID, String> names) {
        player.sendMessage(Lang.important("Log", "Closing thread.."));
        if (datas.isEmpty()) {
            player.sendMessage(Lang.important("Log", "No messages were found."));
            return;
        }
        player.sendMessage(Lang.important("Log", "Listing logging:"));
        for (LogData data : datas) {
            player.sendMessage(Lang.important("Log",
                    ":: [" + TimeUtil.format(data.getDate()) + "] " + names.get(data.getUUID()) + ": " + data.getMessage()));
        }
        player.sendMessage(Lang.important("Log", "Done."));
    }

}
