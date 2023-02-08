package com.noah.smg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.smg.ServerConstants;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.player.log.LogData;
import com.noah.smg.player.log.LogManager;
import com.noah.smg.util.Lang;
import com.noah.smg.util.TimeUtil;
import com.noah.smg.util.player.PlayerUtil;
import org.apache.commons.lang.StringUtils;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class LogCommand extends Command {

    private static final DateTimeFormatter DATE_FORMAT =  DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss", ServerConstants.LOCALE);

    private LogManager logManager;
    private UUIDManager uuidManager;

    public LogCommand(LogManager logManager, UUIDManager uuidManager) {
        super("log", Ranks.ADMIN.getPower(),
                Lang.helpMenu("Log",
                        "/log <name|uuid> <date>",
                              "/log <name|uuid> <message>",
                              "/log queue",
                              "/log force"));
        this.logManager = logManager;
        this.uuidManager = uuidManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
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

            String name = args[0];
            UUID uuid;
            if (!UUIDManager.UUID_PATTERN.matcher(name).matches()) uuid = uuidManager.getUUID(name);
            else {
                uuid = UUID.fromString(name);
                name = uuidManager.getName(uuid);
            }

            if (uuid == null) {
                player.sendMessage(Lang.important("Log", "Player with the name, %s, could not be found.", name));
                return CommandReturn.EXIT;
            }

            if (name == null) {
                player.sendMessage(Lang.important("Log", "Player with the UUID, %s, could not be found.", uuid.toString()));
                return CommandReturn.EXIT;
            }

            Map<String, String> flags = getFlags(StringUtils.join(args, ' ', 1, args.length));
            player.sendMessage(Lang.important("Log", "Using flags %s..", "[" + StringUtils.join(flags.entrySet(), ", ") + "]"));
            player.sendMessage(Lang.important("Log", "Loading messages for %s (%s)..", name, uuid.toString()));
            player.sendMessage(Lang.important("Log", "Opening thread..", name, uuid.toString()));
            this.logManager.search(uuid, flags, callback -> display(player, callback));

            return CommandReturn.EXIT;
        }

        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(PlayerData data, String[] args) {
        if (args.length == 1) {
            List<String> online = PlayerUtil.getOnlinePlayersNames();
            online.addAll(Arrays.asList("force", "queue"));
            return online;
        }
        return ImmutableList.of();
    }

    private void display(PlayerData player, List<LogData> datas) {
        player.sendMessage(Lang.important("Log", "Closing thread.."));
        if (datas.isEmpty() || datas.size() <= 0) {
            player.sendMessage(Lang.important("Log", "No messages were found."));
            return;
        }
        player.sendMessage(Lang.important("Log", "Listing logging:"));
        for (LogData data : datas) {
            String name = uuidManager.getName(data.getUUID());
            LocalDateTime localDateTime = LocalDateTime.ofInstant(data.getDate().toInstant(), ServerConstants.TIME_ZONE);
            player.sendMessage(Lang.important("Log",
                    ":: [" + DATE_FORMAT.format(localDateTime) + "] " + name + ": " + data.getMessage()));
        }
        player.sendMessage(Lang.important("Log", "Done."));
    }

    public static final Pattern TAGS = Pattern.compile("(--(?<option>.+?)\\s+(?<value>.(?:[^-].+?)?(?:(?=--)|$))?)+?");

    private Map<String, String> getFlags(String text) {
        Map<String, String> pairs = new HashMap<>();
        Matcher matcher = TAGS.matcher(text);
        while (matcher.find()) pairs.put(matcher.group("option").trim(), matcher.group("value").trim());
        return pairs;
    }

}
