package com.noah.mg.command.commands;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class MessageCommand {

    public static class Send extends Command {

        private PlayerManager playerManager;

        public Send(PlayerManager playerManager) {
            super("message",
                    Arrays.asList("msg", "tell", "say"),
                    Ranks.MEMBER.getPower(),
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
            MessageCommand.send(data, target, message);
            return CommandReturn.EXIT;
        }
    }

    public static class Reply extends Command {

        public Reply() {
            super("reply", Arrays.asList("r"), Ranks.MEMBER.getPower(), Lang.get("Message", "/reply <message>"));
        }

        @Override
        public CommandReturn execute(PlayerData data, String[] args) {
            if (args.length == 0) return CommandReturn.HELP;
            if (data.getReply() == null) {
                data.sendMessage(Lang.wrong("Message", "You can only use reply when you have sent a message!"));
                return CommandReturn.EXIT;
            }

            String message = StringUtils.join(args, " ");
            MessageCommand.send(data, data.getReply(), message);
            return CommandReturn.EXIT;
        }
    }

    private static void send(PlayerData player, PlayerData target, String message) {
        player.setReply(target);
        target.setReply(player);
        target.sendMessage(Lang.get("Message", "%s to %s: %s", player.getDisplayName(), "you", message));
        player.sendMessage(Lang.get("Message", "%s to %s: %s", "You", target.getDisplayName(), message));
    }

}
