package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class PunishmentCommand extends Command {

    private UUIDManager uuidManager;
    private PlayerManager playerManager;
    private PunishmentManager punishmentManager;

    public PunishmentCommand(UUIDManager uuidManager, PlayerManager playerManager, PunishmentManager punishmentManager) {
        super("punish",
                Arrays.asList("punishment"),
                Ranks.ADMIN.getPower(),
                Lang.important("Punishment", "/punish <name> <type> <reason>")
        );
        this.uuidManager = uuidManager;
        this.playerManager = playerManager;
        this.punishmentManager = punishmentManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        if (args.length >= 3) {
            String name = args[0];
            UUID uuid;
            if (!UUIDManager.UUID_PATTERN.matcher(name).matches()) uuid = uuidManager.getUUID(name);
            else {
                uuid = UUID.fromString(name);
                name = uuidManager.getName(uuid);
            }

            if (uuid == null) {
                player.sendMessage(Lang.important("Punishment", "Player with the name, %s, could not be found.", name));
                return CommandReturn.EXIT;
            }

            if (name == null) {
                player.sendMessage(Lang.important("Punishment", "Player with the UUID, %s, could not be found.", uuid.toString()));
                return CommandReturn.EXIT;
            }

            PlayerData target = this.playerManager.getByUUID(uuid);

            Punishment.Type type = Punishment.Type.from(args[1]);
            if (type == null) {
                player.sendMessage(Lang.important("Punishment", "%s is not a punishment type.", args[1]));
                return CommandReturn.EXIT;
            }

            String reason = StringUtils.join(args, " ", 2, args.length);
            Punishment punishment = punishmentManager.createNonExpiringPunishment(type, player, uuid, reason);
            if (target != null && punishment.isKickableOffense()) target.kick(punishment.toString());

            player.sendMessage(Lang.important("Punishment", "Issued a %s to %s with the reason, '%s'", type.getName().toUpperCase(), name, reason));
            return CommandReturn.EXIT;
        }

        return CommandReturn.HELP;
    }
}
