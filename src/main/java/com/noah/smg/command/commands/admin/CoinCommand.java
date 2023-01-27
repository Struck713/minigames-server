package com.noah.smg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;

public class CoinCommand extends Command {

    private PlayerDataManager playerManager;

    public CoinCommand(final PlayerDataManager playerManager) {
        super("coin", RankData.ADMIN.getPower(), Lang.get("Coin", "/coin <player> <add|remove|set> <amount>"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {
        if (args.length == 3) {

            PlayerData target = this.playerManager.getByName(args[0]);
            if (target == null) {
                player.sendMessage(Lang.wrong("Coin", "The player with the name, %s, doesn't exist!", args[0]));
                return CommandReturn.EXIT;
            }

            String name = target.toBukkit().getName();
            String number = args[2];
            if (!StringUtils.isNumeric(number)) {
                player.sendMessage(Lang.wrong("Coin", "%s is not a real number.", number));
                return CommandReturn.EXIT;
            }

            int coins = target.getCoins();
            int eval = Integer.parseInt(number);
            if (args[1].equalsIgnoreCase("add")) {
                target.setCoins(coins + eval);
                player.sendMessage(Lang.get("Coin", "Gave %s to %s.", eval + " coins", name));
                return CommandReturn.EXIT;
            }
            if (args[1].equalsIgnoreCase("remove")) {
                target.setCoins(coins - eval);
                player.sendMessage(Lang.get("Coin", "Took %s from %s.", eval + " coins", name));
                return CommandReturn.EXIT;
            }
            if (args[1].equalsIgnoreCase("set")) {
                target.setCoins(eval);
                player.sendMessage(Lang.get("Coin", "Set %s to %s.", name + "'s coins", Integer.toString(eval)));
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(PlayerData data, String[] args) {
        if (args.length == 1) return PlayerUtil.getOnlinePlayersNames();
        if (args.length == 2) return Arrays.asList("add", "remove", "set");
        return ImmutableList.of();
    }
}
