package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.hub.log.LogData;
import com.noah.smg.hub.log.LogManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class LogCommand extends Command {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MM-dd-yyyy HH:mm:ss");
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{2}-\\d{2}-\\d{4}$");
    private static final Pattern UUID_PATTERN = Pattern.compile("[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}");

    private LogManager logManager;
    private UUIDManager uuidManager;

    public LogCommand(LogManager logManager, UUIDManager uuidManager) {
        super("log", RankData.ADMIN.getPower(),
                Lang.helpMenu("Log",
                        "/log name <name>",
                              "/log uuid <uuid>",
                              "/log date <day> <month> <year>",
                              "/log date <date>"));
        this.logManager = logManager;
        this.uuidManager = uuidManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String name, String[] args) {
        if (name.equalsIgnoreCase("log")) {
            Player bukkitPlayer = player.getPlayer();
            if (args.length == 0) {
                return CommandReturn.HELP;
            }
            if (args.length == 2) {

                String params = args[1];
                if (args[0].equalsIgnoreCase("date")) {
                    if (!DATE_PATTERN.matcher(params).matches()) {
                        bukkitPlayer.sendMessage(Lang.important("Log", "That is not a date."));
                        return CommandReturn.EXIT;
                    }

                    String[] date = params.split("-");
                    int parsedMonth = Integer.parseInt(date[0]) - 1;
                    int parsedDay = Integer.parseInt(date[1]);
                    int parsedYear = Integer.parseInt(date[2]);

                    bukkitPlayer.sendMessage(Lang.important("Log", "Loading messages for " + params + ".."));
                    List<LogData> datas = logManager.getByDate(parsedDay, parsedMonth, parsedYear);
                    display(bukkitPlayer, datas);
                    return CommandReturn.EXIT;
                }

                if (args[0].equalsIgnoreCase("name")) {
                    UUID uuid = uuidManager.getUUID(params);
                    if (uuid == null) {
                        bukkitPlayer.sendMessage(Lang.important("Log", "That player does not exist."));
                        return CommandReturn.EXIT;
                    }
                    bukkitPlayer.sendMessage(Lang.important("Log", "Loading messages for " + uuid.toString() + ".."));
                    List<LogData> datas = logManager.getByUUID(uuid);
                    display(bukkitPlayer, datas);
                    return CommandReturn.EXIT;
                }

                if (args[0].equalsIgnoreCase("uuid")) {
                    if (!UUID_PATTERN.matcher(params).matches()) {
                        bukkitPlayer.sendMessage(Lang.important("Log", "That is not a UUID."));
                        return CommandReturn.EXIT;
                    }

                    UUID uuid = UUID.fromString(params);
                    bukkitPlayer.sendMessage(Lang.important("Log", "Loading messages for " + uuid.toString() + ".."));
                    List<LogData> datas = logManager.getByUUID(uuid);
                    display(bukkitPlayer, datas);
                    return CommandReturn.EXIT;
                }
                return CommandReturn.EXIT;
            }
            return CommandReturn.EXIT;
        }
        return CommandReturn.EXIT;
    }

    public void display(Player bukkitPlayer, List<LogData> datas) {
        bukkitPlayer.sendMessage(Lang.important("Log", "Closing thread.."));
        if (datas.isEmpty() || datas.size() <= 0) {
            bukkitPlayer.sendMessage(Lang.important("Log", "No messages were found."));
            return;
        }
        bukkitPlayer.sendMessage(Lang.important("Log", "Listing logging:"));
        for (LogData data : datas) {
            String name = uuidManager.getName(data.getUUID());
            bukkitPlayer.sendMessage(Lang.important("Log",
                    ":: [" + DATE_FORMAT.format(data.getDate()) + "] " + name + ": " + data.getMessage()));
        }
        bukkitPlayer.sendMessage(Lang.important("Log", "Done."));
    }

}
