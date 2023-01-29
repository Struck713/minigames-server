package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;

public class MessageCommand extends Command {

    private PlayerManager playerManager;

    public MessageCommand(PlayerManager playerManager) {
        super("message",
                Arrays.asList("msg", "tell", "say"),
                RankData.MEMBER.getPower(),
                Lang.get("Message", "/message <player> <message>")
        );
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        if (args.length <= 1) return CommandReturn.HELP;
        PlayerData target = this.playerManager.getByName(args[0]);
        if (target == null) {
            data.sendMessage(Lang.wrong("Message", "The player, %s, could not be found.", args[0]));
            return CommandReturn.EXIT;
        }

        String message = StringUtils.join(args, " ", 1, args.length);
        target.sendMessage(Lang.get("Message", "%s to %s: %s", data.getDisplayName(), "you", message));
        data.sendMessage(Lang.get("Message", "%s to %s: %s", "You", target.getDisplayName(), message));
        return CommandReturn.EXIT;
    }
}
