package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import java.util.Arrays;

public class ServerCommand extends Command {

    private String menu;
    private long initialized;

    public ServerCommand() {
        super("server", Ranks.ADMIN.getPower(), Lang.important("Server", "/server"));

        StringBuilder builder = new StringBuilder();
        builder.append(Lang.DIVIDER + "\n");
        builder.append(ServerConstants.PRIMARY_COLOR.toString() + ChatColor.BOLD + "Server Information\n");
        builder.append(" \n");
        builder.append(ChatColor.GRAY + "Server uptime: %s.\n");
        builder.append(ChatColor.GRAY + "Current heap usage: %s\n");
        builder.append(ChatColor.GRAY + "Active threads: %s\n");
        builder.append(" \n");
        builder.append(Lang.DIVIDER);
        this.menu = builder.toString();

        this.initialized = System.currentTimeMillis();
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        long uptime = System.currentTimeMillis() - this.initialized;

        int activeThreads = Bukkit.getScheduler().getActiveWorkers().size();

        final Runtime runtime = Runtime.getRuntime();
        long bytes = 1000000L;
        long total = runtime.totalMemory() / bytes;
        long usage = total - runtime.freeMemory() / bytes;
        String formattedUsage = usage + "/" + total + " MB";

        data.sendMessage(
                Lang.format(
                        this.menu,
                        Arrays.asList(TimeUtil.format(uptime), formattedUsage, Integer.toString(activeThreads)),
                        ChatColor.WHITE,
                        ChatColor.GRAY)
        );
        return CommandReturn.EXIT;
    }
}
