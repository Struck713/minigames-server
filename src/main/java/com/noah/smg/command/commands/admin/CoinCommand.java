package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class CoinCommand extends Command {
    private PlayerDataManager playerManager;

    public CoinCommand(final PlayerDataManager playerManager) {
        super("coin", RankData.ADMIN.getPower(), Lang.get("Coin", "/coin <player> <add/remove> <amount>"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String command, final String[] args) {
        if (command.equalsIgnoreCase("coin")) {
            final Player bukkitPlayer = player.getPlayer();
            if (args.length == 3) {
                final PlayerData target = this.playerManager.getByName(args[0]);
                if (target == null) {
                    bukkitPlayer.sendMessage(Lang.get("Coin", "That isn't a real player."));
                    return CommandReturn.EXIT;
                }
                final String name = target.getPlayer().getName();
                final String number = args[2];
                if (!StringUtils.isNumeric(number)) {
                    bukkitPlayer.sendMessage(Lang.get("Coin", "That isn't a real number."));
                    return CommandReturn.EXIT;
                }
                final int coins = target.getCoins();
                final int eval = Integer.parseInt(number);
                if (args[1].equalsIgnoreCase("add")) {
                    target.setCoins(coins + eval);
                    bukkitPlayer.sendMessage(Lang.get("Coin", "Gave " + ChatColor.YELLOW + eval + " coins" + ChatColor.GRAY + " to " + ChatColor.YELLOW + name + ChatColor.GRAY + "."));
                    return CommandReturn.EXIT;
                }
                if (args[1].equalsIgnoreCase("remove")) {
                    target.setCoins(coins - eval);
                    bukkitPlayer.sendMessage(Lang.get("Coin", "Took " + ChatColor.YELLOW + eval + " coins" + ChatColor.GRAY + " from " + ChatColor.YELLOW + name + ChatColor.GRAY + "."));
                    return CommandReturn.EXIT;
                }
            }
            return CommandReturn.HELP;
        }
        return CommandReturn.EXIT;
    }
}
