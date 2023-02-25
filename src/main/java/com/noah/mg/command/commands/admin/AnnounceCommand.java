package com.noah.mg.command.commands.admin;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.TitleUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

public class AnnounceCommand extends Command {

    public AnnounceCommand() {
        super("announce", SlimeRank.ADMIN.getPower(), Lang.get("Announce", "/announce <message>"));
    }

    @Override
    public CommandReturn execute(SlimePlayer data, String[] args) {
        if (args.length == 0) return CommandReturn.HELP;
        String message = StringUtils.join(args, " ");
        Bukkit.getOnlinePlayers().forEach(player -> TitleUtil.sendTitle(player, ServerConstants.PRIMARY_COLOR + "Announcement", ChatColor.GRAY + message));
        return CommandReturn.EXIT;
    }
}
