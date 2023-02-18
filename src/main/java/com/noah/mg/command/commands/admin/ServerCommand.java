package com.noah.mg.command.commands.admin;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.player.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Server;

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
        builder.append(ChatColor.GRAY + "Other commands: " + ChatColor.WHITE + "/server clean" + ChatColor.GRAY + ", " + ChatColor.WHITE + "/server reload\n");
        builder.append(" \n");
        builder.append(Lang.DIVIDER);
        this.menu = builder.toString();

        this.initialized = System.currentTimeMillis();
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("clean")) {
                System.gc();
                data.sendMessage(Lang.important("Server", "Executed the %s.", "garbage collector"));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("reload")) {
                PlayerUtil.broadcast(Lang.important("Server", "%s issued a %s.", data.getDisplayName(), "server reload"));
                Bukkit.reload();
                return CommandReturn.EXIT;
            }
        }

        long uptime = System.currentTimeMillis() - this.initialized;
        int activeThreads = Bukkit.getScheduler().getPendingTasks().size();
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
