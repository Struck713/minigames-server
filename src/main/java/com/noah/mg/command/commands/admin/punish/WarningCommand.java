package com.noah.mg.command.commands.admin.punish;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.UUID;

public class WarningCommand extends Command {

    private UUIDManager uuidManager;
    private PlayerManager playerManager;
    private PunishmentManager punishmentManager;

    public WarningCommand(UUIDManager uuidManager, PlayerManager playerManager, PunishmentManager punishmentManager) {
        super("warning",
                Arrays.asList("warn"),
                SlimeRank.ADMIN.getPower(),
                Lang.important("Warning", "/warning <name> <reason>")
        );
        this.uuidManager = uuidManager;
        this.playerManager = playerManager;
        this.punishmentManager = punishmentManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        if (args.length >= 2) {
            SlimePlayer target = this.playerManager.getByName(args[0]);
            UUID online = target == null ? null : target.getUUID();
            String reason = StringUtils.join(args, " ", 1, args.length);
            this.punishmentManager.getDatabase().call("look up " + args[0],
                    () -> online != null ? online : this.uuidManager.getUUID(args[0]),
                    uuid -> this.warn(player, uuid, args[0], reason),
                    failure -> player.sendMessage(Lang.important("Warning", "Could not look up %s.", args[0])));
            return CommandReturn.EXIT;
        }

        return CommandReturn.HELP;
    }

    private void warn(SlimePlayer player, UUID uuid, String name, String reason) {
        if (uuid == null) {
            player.sendMessage(Lang.important("Warning", "Player with the name, %s, could not be found.", name));
            return;
        }

        this.punishmentManager.createWarning(player, uuid, reason, punishment -> {
            SlimePlayer target = this.playerManager.getByUUID(uuid);
            if (target != null) target.sendMessage(punishment.toString());
            String targetName = target != null ? target.getDisplayName() : name;
            this.playerManager.sendStaffMessage(SlimeRank.MOD, "Warning", "%s was warned by %s with the reason, \"%s\"", targetName, player.getDisplayName(), reason);
        });
    }
}
