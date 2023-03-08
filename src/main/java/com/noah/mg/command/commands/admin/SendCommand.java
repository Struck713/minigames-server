package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;

public class SendCommand extends Command {

    private PlayerManager playerManager;

    public SendCommand(PlayerManager playerManager) {
        super("send", SlimeRank.DEVELOPER.getPower(), Lang.get("Send", "/send <player|all>"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer data, String[] args) {
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("all")) {
                for (SlimePlayer target : this.playerManager.getPlayers()) this.playerManager.transport(target, data);
                data.sendMessage(Lang.get("Send", "Sent %s to %s.", Lang.number(this.playerManager.getPlayers().size(), "player"), "your lobby"));
                return CommandReturn.EXIT;
            }

            SlimePlayer target = this.playerManager.getByName(args[0]);
            if (target == null) {
                data.sendMessage(Lang.wrong("Send", "%s is not online!", args[0]));
                return CommandReturn.EXIT;
            }

            this.playerManager.transport(target, data);
            data.sendMessage(Lang.get("Send", "Sent %s to %s.", target.getName(), "your lobby"));
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }

}
