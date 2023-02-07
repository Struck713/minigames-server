package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.List;

public class KickCommand extends Command {

    private static final String MESSAGE = " \n" +
            ChatColor.GREEN.toString() + ChatColor.BOLD + "KICKED\n" +
            "\n " +
            ChatColor.GRAY + "You were kicked by " + ChatColor.WHITE + "%s" + ChatColor.GRAY + " for:\n" +
            "%s\n";

    private PlayerManager playerManager;

    public KickCommand(PlayerManager playerManager) {
        super("kick", Ranks.MOD.getPower(), Lang.get("Kick", "/kick <player> <reason>"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        if (args.length >= 2) {
            PlayerData target = this.playerManager.getByName(args[0]);
            if (target == null) {
                player.sendMessage(Lang.wrong("Kick", "%s is not online!", args[0]));
                return CommandReturn.EXIT;
            }

            String reason = StringUtils.join(args, ' ', 1, args.length);
            player.sendMessage(String.format(KickCommand.MESSAGE, player.getDisplayName(), reason));
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }
}
