package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.player.TitleUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

public class AnnounceCommand extends Command {

    public AnnounceCommand() {
        super("announce", RankData.OWNER.getPower(), Lang.get("Announce", "/announce <message>"));
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        if (args.length == 0) return CommandReturn.HELP;
        String message = StringUtils.join(args, " ");
        Bukkit.getOnlinePlayers().forEach(player -> TitleUtil.sendTitle(player, ServerConstants.PRIMARY_COLOR + "Announcement", ChatColor.GRAY + message));
        return CommandReturn.EXIT;
    }
}
