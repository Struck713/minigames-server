package com.noah.smg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;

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
                    player.sendMessage(Lang.get("Rank", "The player with the name, %s doesn't exist!", args[0]));
                    return CommandReturn.EXIT;
                }

                RankData data = target.getRank();
                player.sendMessage(Lang.get("Rank", "%s's rank is %s.", target.getName(), data.getName()));
                return CommandReturn.EXIT;
            }
        }

        if (args.length == 3) {
            if (args[1].equalsIgnoreCase("set")) {

                RankData rank = RankData.getByName(args[2]);
                if (rank == null) {
                    player.sendMessage(Lang.wrong("Rank", "Unknown rank, %s.", args[2]));
                    return CommandReturn.EXIT;
                }

                PlayerData target = this.playerManager.getByName(args[0]);
                if (target == null) {
                    player.sendMessage(Lang.wrong("Rank", "The player with the name, %s doesn't exist!", args[0]));
                    return CommandReturn.EXIT;
                }

                RankData playerRank = player.getRank();
                RankData selectedRank = target.getRank();

                if (playerRank.getPower() < selectedRank.getPower()) {
                    player.sendMessage(Lang.wrong("Rank", "You cannot modify this player's rank."));
                    return CommandReturn.EXIT;
                }
                if (playerRank.getPower() < rank.getPower()) {
                    player.sendMessage(Lang.wrong("Rank", "You don't have permission to use this rank."));
                    return CommandReturn.EXIT;
                }

                player.sendMessage(Lang.get("Rank", "%s's rank is now %s.", target.getName(), rank.getName()));
                target.sendMessage(Lang.get("Rank", "Your rank is now %s.", rank.getName()));
                target.setRank(rank);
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
