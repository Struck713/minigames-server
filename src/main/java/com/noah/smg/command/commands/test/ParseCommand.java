package com.noah.smg.command.commands.test;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.ChatColor;

public class ParseCommand extends Command {

    public ParseCommand() {
        super("parse", RankData.ADMIN.getPower(), Lang.get("parse", "Parse color codes."));
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {
        StringBuilder stringBuilder = new StringBuilder();
        for (String arg : args) stringBuilder.append(arg + " ");
        stringBuilder.trimToSize();
        PlayerUtil.broadcast(ChatColor.translateAlternateColorCodes('&', stringBuilder.toString()));
        return CommandReturn.EXIT;
    }
}
