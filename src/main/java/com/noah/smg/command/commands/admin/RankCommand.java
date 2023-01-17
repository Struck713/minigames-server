package com.noah.smg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.smg.Hub;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class RankCommand extends Command {

    private PlayerDataManager playerManager;

    public RankCommand(PlayerDataManager playerManager) {
        super("rank", RankData.ADMIN.getPower(),
                Lang.helpMenu("Rank",
                    "/rank <name> view",
                    "/rank <name> set <rank>",
                    "/rank list"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, final String[] args) {

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                player.sendMessage(Lang.regMenu("Rank",
                        "Listing ranks:",
                        RankData.getRankNames().toArray(new String[] {})
                ));
                return CommandReturn.EXIT;
            }
        }

        if (args.length == 2) {
            if (args[1].equalsIgnoreCase("view")) {
                PlayerData target = this.playerManager.getByName(args[0]);
                if (target == null) {
                    player.sendMessage(Lang.get("Rank", "The player with the name, " + ChatColor.YELLOW + args[0] + ChatColor.GRAY + " doesn't exist!"));
                    return CommandReturn.EXIT;
                }

                RankData data = target.getRank();
                player.sendMessage(Lang.get("Rank", ChatColor.YELLOW + target.getName() + ChatColor.GRAY + "'s rank is " + ChatColor.YELLOW + data.getName() + ChatColor.GRAY +  "."));
                return CommandReturn.EXIT;
            }
        }

        if (args.length == 3) {
            if (args[1].equalsIgnoreCase("set")) {

                RankData rank = RankData.getByName(args[2]);
                if (rank == null) {
                    player.sendMessage(Lang.get("Rank", "Unknown rank, " + ChatColor.YELLOW + args[2] + ChatColor.GRAY + "."));
                    return CommandReturn.EXIT;
                }

                PlayerData target = this.playerManager.getByName(args[0]);
                if (target == null) {
                    player.sendMessage(Lang.get("Rank", "The player with the name, " + ChatColor.YELLOW + args[0] + ChatColor.GRAY + " doesn't exist!"));
                    return CommandReturn.EXIT;
                }

                final RankData playerRank = player.getRank();
                final RankData selectedRank = target.getRank();

                if (playerRank.getPower() < selectedRank.getPower()) {
                    player.sendMessage(Lang.get("Rank", "You cannot modify this player's rank."));
                    return CommandReturn.EXIT;
                }
                if (playerRank.getPower() < rank.getPower()) {
                    player.sendMessage(Lang.get("Rank", "You don't have permission to use this rank."));
                    return CommandReturn.EXIT;
                }

                player.sendMessage(Lang.get("Rank", ChatColor.WHITE + target.getDisplayName() + ChatColor.GRAY + " is now " + ChatColor.WHITE + rank.getName() + ChatColor.WHITE + "."));
                target.sendMessage(Lang.get("Rank", "Your rank is now " + ChatColor.WHITE + rank.getName() + ChatColor.WHITE + "."));
                target.setRank(rank);
                target.getPlayer().updateCommands();
                return CommandReturn.EXIT;
            }
        }

        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(PlayerData data, String[] args) {
        if (args.length == 1) return PlayerUtil.getOnlinePlayersNames();
        if (args.length == 2) return Arrays.asList("view", "set");
        if (args.length == 3) return RankData.getRankNames();
        return ImmutableList.of();
    }
}
