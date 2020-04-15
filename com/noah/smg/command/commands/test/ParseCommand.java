package com.noah.smg.command.commands.test;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.Rank;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class ParseCommand extends Command {
    public ParseCommand() {
        super("parse", Rank.ADMIN.getPower(), Lang.get("parse", "Parse color codes."));
    }

    @Override
    public CommandReturn execute(final ConnectedPlayer player, final String command, final String[] args) {
        if (command.equalsIgnoreCase("parse")) {
            final Player bukkitPlayer = player.getPlayer();
            final StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < args.length; ++i) {
                stringBuilder.append(args[i] + " ");
            }
            final String parse = stringBuilder.toString().trim();
            PlayerUtil.broadcast(ChatColor.translateAlternateColorCodes('&', parse));
        }
        return CommandReturn.EXIT;
    }
}
