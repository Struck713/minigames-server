package com.noah.mg.command.commands.admin.punish;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.punish.PunishmentData;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.player.punish.PunishmentTerms;
import com.noah.mg.util.Lang;
import org.apache.commons.lang3.tuple.Pair;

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

                Optional<PunishmentTerms> terms;
                try {
                    terms = PunishmentTerms.parse(Arrays.copyOfRange(args, 1, args.length));
                } catch (IllegalArgumentException exception) {
                    player.sendMessage(Lang.important("Mute", "%s is not a valid duration.", args[1]));
                    return CommandReturn.EXIT;
                }
                if (terms.isEmpty()) return CommandReturn.HELP;

                SlimePlayer target = this.playerManager.getByName(args[0]);
                UUID online = target == null ? null : target.getUUID();
                this.punishmentManager.getDatabase().call("look up " + args[0],
                        () -> online != null ? online : this.uuidManager.getUUID(args[0]),
                        uuid -> this.mute(player, uuid, args[0], terms.get()),
                        failure -> player.sendMessage(Lang.important("Mute", "Could not look up %s.", args[0])));
                return CommandReturn.EXIT;
            }

            return CommandReturn.HELP;
        }

        private void mute(SlimePlayer player, UUID uuid, String name, PunishmentTerms terms) {
            if (uuid == null) {
                player.sendMessage(Lang.important("Mute", "Player with the name, %s, could not be found.", name));
                return;
            }

            this.punishmentManager.createMute(player, uuid, terms.reason(), terms.expiration(Instant.now()), punishment -> {
                SlimePlayer target = this.playerManager.getByUUID(uuid);
                if (target != null) target.sendMessage(punishment.toString());
                String targetName = target != null ? target.getDisplayName() : name;
                this.playerManager.sendStaffMessage(SlimeRank.MOD, "Mute", "%s was muted by %s %s with the reason, \"%s\"", targetName, player.getDisplayName(), terms.describeLength(), terms.reason());
            });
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
                SlimePlayer target = this.playerManager.getByName(args[0]);
                UUID online = target == null ? null : target.getUUID();
                this.punishmentManager.getDatabase().call("look up the mute of " + args[0],
                        () -> {
                            UUID uuid = online != null ? online : this.uuidManager.getUUID(args[0]);
                            return Pair.of(uuid, uuid == null ? null : this.punishmentManager.load(uuid));
                        },
                        found -> this.unmute(player, args[0], found.getLeft(), found.getRight()),
                        failure -> player.sendMessage(Lang.important("Mute", "Could not look up %s.", args[0])));
                return CommandReturn.EXIT;
            }

            return CommandReturn.HELP;
        }

        private void unmute(SlimePlayer player, String name, UUID uuid, PunishmentData punishmentData) {
            if (uuid == null) {
                player.sendMessage(Lang.important("Mute", "Player with the name, %s, could not be found.", name));
                return;
            }
            if (!punishmentData.isMuted()) {
                player.sendMessage(Lang.important("Mute", "%s is not muted.", name));
                return;
            }

            this.punishmentManager.revokeMute(player, uuid, () -> {
                SlimePlayer target = this.playerManager.getByUUID(uuid);
                String targetName = target != null ? target.getDisplayName() : name;
                this.playerManager.sendStaffMessage(SlimeRank.MOD, "Mute", "%s was unmuted by %s.", targetName, player.getDisplayName());
            });
        }
    }

}
