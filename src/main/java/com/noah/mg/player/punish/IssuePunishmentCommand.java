package com.noah.mg.player.punish;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.util.Lang;

import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

/** /ban and /mute. Warnings have no duration, so they have their own command. */
public class IssuePunishmentCommand extends Command {

    private final Punishment.Type type;
    private final UUIDManager uuidManager;
    private final PlayerManager playerManager;
    private final PunishmentManager punishmentManager;

    /** @param type {@code BAN} or {@code MUTED} */
    public IssuePunishmentCommand(Punishment.Type type, UUIDManager uuidManager, PlayerManager playerManager, PunishmentManager punishmentManager) {
        super(type.getName().toLowerCase(),
                SlimeRank.ADMIN.getPower(),
                Lang.important(type.getName(), "/" + type.getName().toLowerCase() + " <name> (30m|12h|7d|2w) <reason>")
        );
        this.type = type;
        this.uuidManager = uuidManager;
        this.playerManager = playerManager;
        this.punishmentManager = punishmentManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        if (args.length < 2) return CommandReturn.HELP;

        Optional<PunishmentTerms> terms;
        try {
            terms = PunishmentTerms.parse(Arrays.copyOfRange(args, 1, args.length));
        } catch (IllegalArgumentException exception) {
            player.sendMessage(Lang.important(this.type.getName(), "%s is not a valid duration.", args[1]));
            return CommandReturn.EXIT;
        }
        if (terms.isEmpty()) return CommandReturn.HELP;

        SlimePlayer target = this.playerManager.getByName(args[0]);
        UUID online = target == null ? null : target.getUUID();
        this.punishmentManager.getDatabase().call("look up " + args[0],
                () -> online != null ? online : this.uuidManager.getUUID(args[0]),
                uuid -> this.issue(player, uuid, args[0], terms.get()),
                failure -> player.sendMessage(Lang.important(this.type.getName(), "Could not look up %s.", args[0])));
        return CommandReturn.EXIT;
    }

    private void issue(SlimePlayer player, UUID uuid, String name, PunishmentTerms terms) {
        if (uuid == null) {
            player.sendMessage(Lang.important(this.type.getName(), "Player with the name, %s, could not be found.", name));
            return;
        }

        Instant expiration = terms.expiration(Instant.now());
        if (this.type == Punishment.Type.BAN) {
            this.punishmentManager.createBan(player, uuid, terms.reason(), expiration, ban -> {
                SlimePlayer target = this.playerManager.getByUUID(uuid);
                this.tellStaff(player, target, name, terms);
                if (target != null) target.kick(ban.toString());
            });
            return;
        }

        this.punishmentManager.createMute(player, uuid, terms.reason(), expiration, mute -> {
            SlimePlayer target = this.playerManager.getByUUID(uuid);
            if (target != null) target.sendMessage(mute.toString());
            this.tellStaff(player, target, name, terms);
        });
    }

    private void tellStaff(SlimePlayer issuer, SlimePlayer target, String name, PunishmentTerms terms) {
        this.playerManager.sendStaffMessage(SlimeRank.MOD, this.type.getName(),
                "%s was " + this.type.getVerb() + " by %s %s with the reason, \"%s\"",
                target != null ? target.getDisplayName() : name, issuer.getDisplayName(), terms.describeLength(), terms.reason());
    }

}
