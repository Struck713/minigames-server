package com.noah.mg.command.commands;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.UUID;

public class MessageCommand {

    public static class Send extends Command {

        private PlayerManager playerManager;

        public Send(PlayerManager playerManager) {
            super("message",
                    Arrays.asList("msg", "tell", "say"),
                    SlimeRank.MEMBER.getPower(),
                    Lang.get("Message", "/message <player> <message>")
            );
            this.playerManager = playerManager;
        }

        @Override
        public CommandReturn execute(SlimePlayer data, String[] args) {
            if (args.length <= 1) return CommandReturn.HELP;
            SlimePlayer target = this.playerManager.getByName(args[0]);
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

        private PlayerManager playerManager;

        public Reply(PlayerManager playerManager) {
            super("reply", Arrays.asList("r"), SlimeRank.MEMBER.getPower(), Lang.get("Message", "/reply <message>"));
            this.playerManager = playerManager;
        }

        @Override
        public CommandReturn execute(SlimePlayer data, String[] args) {
            if (args.length == 0) return CommandReturn.HELP;

            UUID replyUUID = data.getReply();
            if (replyUUID == null) {
                data.sendMessage(Lang.wrong("Message", "You can only use reply when you have sent a message!"));
                return CommandReturn.EXIT;
            }

            SlimePlayer reply = this.playerManager.getByUUID(replyUUID);
            if (reply == null) {
                data.sendMessage(Lang.wrong("Message", "The last person you replied to is offline."));
                return CommandReturn.EXIT;
            }

            String message = StringUtils.join(args, " ");
            MessageCommand.send(data, reply, message);
            return CommandReturn.EXIT;
        }
    }

    private static void send(SlimePlayer player, SlimePlayer target, String message) {
        if (player.isMuted()) {
            player.sendMessage(Punishment.mutedNotice());
            return;
        }
        player.setReply(target.getUUID());
        target.setReply(player.getUUID());
        target.sendMessage(Lang.get("Message", "%s to %s: %s", player.getDisplayName(), "you", message));
        player.sendMessage(Lang.get("Message", "%s to %s: %s", "You", target.getDisplayName(), message));
    }

}
