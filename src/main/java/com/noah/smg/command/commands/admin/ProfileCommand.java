package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.player.statistics.TimeStats;
import com.noah.smg.util.Lang;
import com.noah.smg.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

import java.util.UUID;

public class ProfileCommand extends Command {

    private UUIDManager uuidManager;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;

    public ProfileCommand(UUIDManager uuidManager, PlayerManager playerManager, StatisticsManager statisticsManager) {
        super("profile", Ranks.ADMIN.getPower(), Lang.important("Profile", "/profile <uuid|name>"));
        this.uuidManager = uuidManager;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        if (args.length == 1) {

            String name = args[0];
            UUID uuid;
            if (!UUIDManager.UUID_PATTERN.matcher(name).matches()) uuid = uuidManager.getUUID(name);
            else {
                uuid = UUID.fromString(name);
                name = uuidManager.getName(uuid);
            }

            if (uuid == null) {
                player.sendMessage(Lang.important("Log", "Player with the name, %s, could not be found.", name));
                return CommandReturn.EXIT;
            }

            if (name == null) {
                player.sendMessage(Lang.important("Log", "Player with the UUID, %s, could not be found.", uuid.toString()));
                return CommandReturn.EXIT;
            }

            PlayerData target = this.playerManager.getByUUID(uuid);
            if (target == null) {
                TimeStats time = this.statisticsManager.getTimeStatistic(uuid);
                long difference = System.currentTimeMillis() - time.getLast();
                player.sendMessage(Lang.important("Seen", "%s was online %s ago.", name, TimeUtil.format(difference)));
                return CommandReturn.EXIT;
            }

            player.sendMessage(Lang.important("Seen",  "%s is %s.", target.getName(), "online"));

            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }
}
