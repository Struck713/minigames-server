package com.noah.mg.player.punish;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.database.Pending;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.util.Lang;

import java.util.List;
import java.util.UUID;

/** /unban and /unmute. */
public class RevokePunishmentCommand extends Command {

    private final Punishment.Type type;
    private final UUIDManager uuidManager;
    private final PlayerManager playerManager;
    private final PunishmentManager punishmentManager;

    /** @param type {@code BAN} or {@code MUTED} */
    public RevokePunishmentCommand(Punishment.Type type, UUIDManager uuidManager, PlayerManager playerManager, PunishmentManager punishmentManager) {
        super("un" + type.getName().toLowerCase(),
                type == Punishment.Type.BAN ? List.of("pardon") : List.of(),
                SlimeRank.ADMIN.getPower(),
                Lang.important(type.getName(), "/un" + type.getName().toLowerCase() + " <name>")
        );
        this.type = type;
        this.uuidManager = uuidManager;
        this.playerManager = playerManager;
        this.punishmentManager = punishmentManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        if (args.length != 1) return CommandReturn.HELP;

        // Someone banned is not online. A player who is may have taken the name they had.
        Pending<UUID> lookup = this.type == Punishment.Type.BAN
                ? this.uuidManager.findStoredUuid(args[0])
                : this.uuidManager.findUuid(args[0]);
        lookup.then(uuid -> this.revoke(player, args[0], uuid), () -> this.tellLookupFailed(player, args[0]));
        return CommandReturn.EXIT;
    }

    private void tellLookupFailed(SlimePlayer player, String name) {
        player.sendMessage(Lang.important(this.type.getName(), "Could not look up %s.", name));
    }

    private void revoke(SlimePlayer player, String name, UUID uuid) {
        if (uuid == null) {
            player.sendMessage(Lang.important(this.type.getName(), "Player with the name, %s, could not be found.", name));
            return;
        }

        this.punishmentManager.find(uuid).then(
                punishments -> this.revoke(player, name, uuid, punishments),
                () -> this.tellLookupFailed(player, name));
    }

    private void revoke(SlimePlayer player, String name, UUID uuid, PunishmentData punishmentData) {
        boolean ban = this.type == Punishment.Type.BAN;
        if (!(ban ? punishmentData.isBanned() : punishmentData.isMuted())) {
            player.sendMessage(Lang.important(this.type.getName(), "%s is not " + this.type.getVerb() + ".", name));
            return;
        }

        Runnable tellStaff = () -> {
            SlimePlayer target = this.playerManager.getByUUID(uuid);
            this.playerManager.sendStaffMessage(SlimeRank.MOD, this.type.getName(), "%s was un" + this.type.getVerb() + " by %s.",
                    target != null ? target.getDisplayName() : name, player.getDisplayName());
        };
        if (ban) this.punishmentManager.revokeBan(player, uuid, tellStaff);
        else this.punishmentManager.revokeMute(player, uuid, tellStaff);
    }

}
