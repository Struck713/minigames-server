package com.noah.mg.command.commands.admin.punish;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentData;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.player.punish.PunishmentTerms;
import com.noah.mg.util.Lang;

import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

public class MuteCommand {

    public static class Init extends Command {

        private UUIDManager uuidManager;
        private PlayerManager playerManager;
        private PunishmentManager punishmentManager;

        public Init(UUIDManager uuidManager, PlayerManager playerManager, PunishmentManager punishmentManager) {
            super("mute",
                    SlimeRank.ADMIN.getPower(),
                    Lang.important("Mute", "/mute <name> (30m|12h|7d|2w) <reason>")
            );
            this.uuidManager = uuidManager;
            this.playerManager = playerManager;
            this.punishmentManager = punishmentManager;
        }

        @Override
        public CommandReturn execute(SlimePlayer player, String[] args) {
            if (args.length >= 2) {

                UUID uuid;
                SlimePlayer target = this.playerManager.getByName(args[0]);
                if (target == null) uuid = this.uuidManager.getUUID(args[0]);
                else uuid = target.getUUID();

                if (uuid == null) {
                    player.sendMessage(Lang.important("Mute", "Player with the name, %s, could not be found.", args[0]));
                    return CommandReturn.EXIT;
                }

                Optional<PunishmentTerms> terms;
                try {
                    terms = PunishmentTerms.parse(Arrays.copyOfRange(args, 1, args.length));
                } catch (IllegalArgumentException exception) {
                    player.sendMessage(Lang.important("Mute", "%s is not a valid duration.", args[1]));
                    return CommandReturn.EXIT;
                }
                if (terms.isEmpty()) return CommandReturn.HELP;

                String reason = terms.get().reason();
                String length = terms.get().describeLength();
                Punishment punishment = this.punishmentManager.createMute(player, uuid, reason, terms.get().expiration(Instant.now()));
                if (target != null) {
                    target.sendMessage(punishment.toString());
                    this.playerManager.sendStaffMessage(SlimeRank.MOD, "Mute", "%s was muted by %s %s with the reason, \"%s\"", target.getDisplayName(), player.getDisplayName(), length, reason);
                } else this.playerManager.sendStaffMessage(SlimeRank.MOD, "Mute", "%s was muted by %s %s with the reason, \"%s\"", args[0], player.getDisplayName(), length, reason);

                return CommandReturn.EXIT;
            }

            return CommandReturn.HELP;
        }
    }

    public static class Revoke extends Command {

        private UUIDManager uuidManager;
        private PlayerManager playerManager;
        private PunishmentManager punishmentManager;

        public Revoke(UUIDManager uuidManager, PlayerManager playerManager, PunishmentManager punishmentManager) {
            super("unmute",
                    SlimeRank.ADMIN.getPower(),
                    Lang.important("Mute", "/unmute <name>")
            );
            this.uuidManager = uuidManager;
            this.playerManager = playerManager;
            this.punishmentManager = punishmentManager;
        }

        @Override
        public CommandReturn execute(SlimePlayer player, String[] args) {
            if (args.length == 1) {
                UUID uuid;
                SlimePlayer target = this.playerManager.getByName(args[0]);
                if (target == null) uuid = this.uuidManager.getUUID(args[0]);
                else uuid = target.getUUID();

                if (uuid == null) {
                    player.sendMessage(Lang.important("Mute", "Player with the name, %s, could not be found.", args[0]));
                    return CommandReturn.EXIT;
                }

                PunishmentData punishmentData = this.punishmentManager.load(uuid);
                if (!punishmentData.isMuted()) {
                    player.sendMessage(Lang.important("Mute", "%s is not muted.", args[0]));
                    return CommandReturn.EXIT;
                }

                this.punishmentManager.revokeMute(uuid);
                if (target != null) {
                    this.playerManager.sendStaffMessage(SlimeRank.MOD, "Mute", "%s was unmuted by %s.", target.getDisplayName(), player.getDisplayName());
                } else this.playerManager.sendStaffMessage(SlimeRank.MOD, "Mute", "%s was unmuted by %s.", args[0], player.getDisplayName());

                return CommandReturn.EXIT;
            }

            return CommandReturn.HELP;
        }
    }

}
