package com.noah.mg.command.commands.admin;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.TitleUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

public class AnnounceCommand extends Command {

    public AnnounceCommand() {
        super("announce", Ranks.ADMIN.getPower(), Lang.get("Announce", "/announce <message>"));
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        if (args.length == 0) return CommandReturn.HELP;
        String message = StringUtils.join(args, " ");
        Bukkit.getOnlinePlayers().forEach(player -> TitleUtil.sendTitle(player, ServerConstants.PRIMARY_COLOR + "Announcement", ChatColor.GRAY + message));
        return CommandReturn.EXIT;
    }
}
