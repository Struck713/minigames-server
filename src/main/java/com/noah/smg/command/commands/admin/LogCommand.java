package com.noah.smg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.log.LogData;
import com.noah.smg.player.log.LogManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.Pair;
import com.noah.smg.util.player.PlayerUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class LogCommand extends Command {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MM-dd-yyyy HH:mm:ss");
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{2}-\\d{2}-\\d{4}$");
    private static final Pattern UUID_PATTERN = Pattern.compile("[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}");

    private LogManager logManager;
    private UUIDManager uuidManager;

    public LogCommand(LogManager logManager, UUIDManager uuidManager) {
        super("log", RankData.ADMIN.getPower(),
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
            if (!UUID_PATTERN.matcher(name).matches()) uuid = uuidManager.getUUID(name);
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

            player.sendMessage(Lang.important("Log", "Loading messages for %s (%s)..", name, uuid.toString()));
            player.sendMessage(Lang.important("Log", "Opening thread..", name, uuid.toString()));
            if (DATE_PATTERN.matcher(args[1]).matches()) {
                logManager.getByDate(uuid, args[1], data -> display(player, data));
            } else {
                StringBuilder message = new StringBuilder();
                for (int i = 1; i < args.length; i++) message.append(args[i] + " ");
                logManager.getByMessage(uuid, message.substring(0, message.length() - 1), data -> display(player, data));
            }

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
            player.sendMessage(Lang.important("Log",
                    ":: [" + DATE_FORMAT.format(data.getDate()) + "] " + name + ": " + data.getMessage()));
        }
        player.sendMessage(Lang.important("Log", "Done."));
    }

    private final Pattern TAG_PATTERN = Pattern.compile("-(.+?)=(.+?)\\b", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private List<Pair<String, String>> findTags(String text) {
        List<Pair<String, String>> pairs = new ArrayList<>();
        Matcher matcher = TAG_PATTERN.matcher(text);
        if (!matcher.matches()) return pairs;
        int groupCount = matcher.groupCount();
        if (groupCount % 2 != 0) return null;

        matcher.group("asd");

        for (int groupIndex = 0; groupIndex < groupCount; groupIndex += 2) {
            String key = matcher.group(groupIndex);
            String value = matcher.group(groupIndex + 1);
            pairs.add(Pair.of(key, value));
        }

        return pairs;
    }

}
