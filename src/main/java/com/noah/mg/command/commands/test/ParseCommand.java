package com.noah.mg.command.commands.test;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.PlayerUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

public class ParseCommand extends Command {

    public ParseCommand() {
        super("parse", Ranks.ADMIN.getPower(), Lang.get("parse", "Parse color codes."));
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {
        String message = ChatColor.translateAlternateColorCodes('&', StringUtils.join(args, " "));
        if (message.startsWith("-")) {
            PlayerUtil.broadcast(message.substring(1));
            return CommandReturn.EXIT;
        }
        player.sendMessage(message);
        return CommandReturn.EXIT;
    }
}
