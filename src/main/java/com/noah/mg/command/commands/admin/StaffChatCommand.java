package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.Arrays;

public class StaffChatCommand extends Command {

    private PlayerManager playerManager;

    public StaffChatCommand(PlayerManager playerManager) {
        super("staffchat",
                Arrays.asList("sc"),
                SlimeRank.HELPER.getPower(),
                Lang.important("Staff Chat", "/staffchat <message>"));
        this.playerManager = playerManager;
    }

 //&cStaff Chat &8- &cOwner &fStruck713&7: &fTest
    @Override
    public CommandReturn execute(SlimePlayer data, String[] args) {
        if (args.length == 0) return CommandReturn.HELP;
        String message = StringUtils.join(args, " ");
        this.playerManager.sendStaffMessage(
                SlimeRank.HELPER,
                "Staff Chat",
                ChatColor.RESET + data.getDisplayName() + ChatColor.GRAY + ": " + ChatColor.WHITE + message
        );
        return CommandReturn.EXIT;
    }
}
