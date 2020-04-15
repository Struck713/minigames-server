package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.Rank;
import com.noah.smg.player.chat.ChatData;
import com.noah.smg.player.chat.ChatManager;
import com.noah.smg.util.Lang;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class LogCommand extends Command {

    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{2}-\\d{2}-\\d{4}$");
    private static final Pattern UUID_PATTERN = Pattern.compile("[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}");

    private ChatManager chatManager;

    public LogCommand(ChatManager chatManager) {
        super("log", Rank.ADMIN.getPower(),
                Lang.helpMenu("Log",
                        "/log name <name>",
                              "/log uuid <uuid>",
                              "/log date <day> <month> <year>",
                              "/log date <date>"));
        this.chatManager = chatManager;
    }

    @Override
    public CommandReturn execute(ConnectedPlayer player, String name, String[] args) {
        if (name.equalsIgnoreCase("log")) {
            Player bukkitPlayer = player.getPlayer();
            if (args.length == 0) {
                return CommandReturn.HELP;
            }
            if (args.length == 2) {
                String params = args[1];
                if (args[0].equalsIgnoreCase("date")) {
                    if (DATE_PATTERN.matcher(params).matches()) {
                        String[] date = params.split("-");
                        int parsedMonth = Integer.parseInt(date[0]) - 1;
                        int parsedDay = Integer.parseInt(date[1]) - 1;
                        int parsedYear = Integer.parseInt(date[2]) - 1;

                        bukkitPlayer.sendMessage(Lang.important("Log", "Loading messages for date.."));
                        try {
                            List<ChatData> datas = chatManager.getByDate(parsedDay, parsedMonth, parsedYear);
                            bukkitPlayer.sendMessage(Lang.important("Log", "Closing thread.."));
                            display(bukkitPlayer, datas);
                        } catch (SQLException e) {}
                        return CommandReturn.EXIT;
                    }
                    bukkitPlayer.sendMessage(Lang.important("Log", "That is not a date."));
                    return CommandReturn.EXIT;
                }
                if (args[0].equalsIgnoreCase("name")) {
                    return CommandReturn.EXIT;
                }
                if (args[0].equalsIgnoreCase("uuid")) {
                    if (!UUID_PATTERN.matcher(params).matches()) {
                        bukkitPlayer.sendMessage(Lang.important("Log", "That is not a UUID."));
                        return CommandReturn.EXIT;
                    }

                    UUID uuid = UUID.fromString(params);
                    bukkitPlayer.sendMessage(Lang.important("Log", "Loading messages for uuid.."));
                    try {
                        List<ChatData> datas = chatManager.getByUUID(uuid);
                        bukkitPlayer.sendMessage(Lang.important("Log", "Listing logging.."));
                        display(bukkitPlayer, datas);
                    } catch (SQLException e) {}

                    return CommandReturn.EXIT;
                }
                return CommandReturn.EXIT;
            }
            return CommandReturn.EXIT;
        }
        return CommandReturn.EXIT;
    }

    public void display(Player bukkitPlayer, List<ChatData> datas) {
        bukkitPlayer.sendMessage(Lang.important("Log", "Closing thread.."));
        if (datas.isEmpty() || datas.size() <= 0) {
            bukkitPlayer.sendMessage(Lang.important("Log", "No messages were found."));
            return;
        }
        Calendar calendar = Calendar.getInstance();
        for (ChatData data : datas) {
            calendar.setTimeInMillis(data.getTimestamp());

            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            int year = calendar.get(Calendar.YEAR);

            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);
            int second = calendar.get(Calendar.SECOND);

            bukkitPlayer.sendMessage(Lang.important("Log",
                    "[" + month + "/" + day + "/" + year + " " + hour + ":" + minute + ":" + second + "] " + data.getUUID() + ": " + data.getMessage()));
        }
    }

}
