package com.noah.mg.command.general;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;

public class SendCommand extends Command {

    private PlayerManager playerManager;
    private PlayerTransport playerTransport;

    public SendCommand(PlayerManager playerManager, PlayerTransport playerTransport) {
        super("send", SlimeRank.DEVELOPER.getPower(), Lang.get("Send", "/send <player|all>"));
        this.playerManager = playerManager;
        this.playerTransport = playerTransport;
    }

    @Override
    public CommandReturn execute(SlimePlayer data, String[] args) {
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("all")) {
                for (SlimePlayer target : this.playerManager.getPlayers()) this.playerTransport.sendToPlayer(target, data);
                data.sendMessage(Lang.get("Send", "Sent %s to %s.", Lang.number(this.playerManager.getPlayers().size(), "player"), "your lobby"));
                return CommandReturn.EXIT;
            }

            SlimePlayer target = this.playerManager.getByName(args[0]);
            if (target == null) {
                data.sendMessage(Lang.wrong("Send", "%s is not online!", args[0]));
                return CommandReturn.EXIT;
            }

            this.playerTransport.sendToPlayer(target, data);
            data.sendMessage(Lang.get("Send", "Sent %s to %s.", target.getName(), "your lobby"));
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }

}
