package com.noah.mg.command.commands.admin.punish;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.punish.Punishment;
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
            UUID uuid;
            SlimePlayer target = this.playerManager.getByName(args[0]);
            if (target == null) uuid = this.uuidManager.getUUID(args[0]);
            else uuid = target.getUUID();

            if (uuid == null) {
                player.sendMessage(Lang.important("Warning", "Player with the name, %s, could not be found.", args[0]));
                return CommandReturn.EXIT;
            }

            String reason = StringUtils.join(args, " ", 1, args.length);
            Punishment punishment = this.punishmentManager.createWarning(player, uuid, reason);
            if (target != null) {
                target.sendMessage(punishment.toString());
                this.playerManager.sendStaffMessage(SlimeRank.MOD, "Warning", "%s was warned by %s with the reason, \"%s\"", target.getDisplayName(), player.getDisplayName(), reason);
            } else this.playerManager.sendStaffMessage(SlimeRank.MOD, "Warning", "%s was warned by %s with the reason, \"%s\"", args[0], player.getDisplayName(), reason);

            return CommandReturn.EXIT;
        }

        return CommandReturn.HELP;
    }
}
