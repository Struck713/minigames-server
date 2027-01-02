package com.noah.mg.player.punish;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.util.Lang;
import org.apache.commons.lang3.tuple.Pair;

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
        SlimePlayer target = this.type == Punishment.Type.BAN ? null : this.playerManager.getByName(args[0]);
        UUID online = target == null ? null : target.getUUID();
        this.punishmentManager.getDatabase().call("look up the " + this.type.getName().toLowerCase() + " of " + args[0],
                () -> {
                    UUID uuid = online != null ? online : this.uuidManager.getUUID(args[0]);
                    return Pair.of(uuid, uuid == null ? null : this.punishmentManager.load(uuid));
                },
                found -> this.revoke(player, args[0], found.getLeft(), found.getRight()),
                failure -> player.sendMessage(Lang.important(this.type.getName(), "Could not look up %s.", args[0])));
        return CommandReturn.EXIT;
    }

    private void revoke(SlimePlayer player, String name, UUID uuid, PunishmentData punishmentData) {
        if (uuid == null) {
            player.sendMessage(Lang.important(this.type.getName(), "Player with the name, %s, could not be found.", name));
            return;
        }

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
