package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.Arrays;

public class StaffChatCommand extends Command {

    private PlayerDataManager playerManager;

    public StaffChatCommand(PlayerDataManager playerManager) {
        super("staffchat",
                Arrays.asList("sc"),
                RankData.HELPER.getPower(),
                Lang.important("Staff Chat", "/staffchat <message>"));
        this.playerManager = playerManager;
    }

 //&cStaff Chat &8- &cOwner &fStruck713&7: &fTest
    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        if (args.length == 0) return CommandReturn.HELP;
        String message = StringUtils.join(args, " ");
        this.playerManager.sendStaffMessage(
                RankData.HELPER,
                "Staff Chat",
                ChatColor.RESET + data.getDisplayName() + ChatColor.GRAY + ": " + ChatColor.WHITE + message
        );
        return CommandReturn.EXIT;
    }
}
