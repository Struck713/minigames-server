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
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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
                player.sendMessage(Lang.get("Coin", "The player with the name, " + ChatColor.YELLOW + args[0] + ChatColor.GRAY + " doesn't exist!"));
                return CommandReturn.EXIT;
            }

            String name = target.getPlayer().getName();
            String number = args[2];
            if (!StringUtils.isNumeric(number)) {
                player.sendMessage(Lang.get("Coin", "That isn't a real number."));
                return CommandReturn.EXIT;
            }

            int coins = target.getCoins();
            int eval = Integer.parseInt(number);
            if (args[1].equalsIgnoreCase("add")) {
                target.setCoins(coins + eval);
                player.sendMessage(Lang.get("Coin", "Gave " + ChatColor.YELLOW + eval + " coins" + ChatColor.GRAY + " to " + ChatColor.YELLOW + name + ChatColor.GRAY + "."));
                return CommandReturn.EXIT;
            }
            if (args[1].equalsIgnoreCase("remove")) {
                target.setCoins(coins - eval);
                player.sendMessage(Lang.get("Coin", "Took " + ChatColor.YELLOW + eval + " coins" + ChatColor.GRAY + " from " + ChatColor.YELLOW + name + ChatColor.GRAY + "."));
                return CommandReturn.EXIT;
            }
            if (args[1].equalsIgnoreCase("set")) {
                target.setCoins(eval);
                player.sendMessage(Lang.get("Coin", "Set " + ChatColor.YELLOW + name + ChatColor.GRAY + "'s coins to " + ChatColor.YELLOW + eval + ChatColor.GRAY + "."));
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
