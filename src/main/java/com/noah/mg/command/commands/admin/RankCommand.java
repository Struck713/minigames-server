package com.noah.mg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.PlayerUtil;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class RankCommand extends Command {

    public static final UUID BLACKLIST = UUID.fromString("1fa898d9-61ec-4a0c-96f3-0a0a0734ca15");

    private PlayerManager playerManager;

    public RankCommand(PlayerManager playerManager) {
        super("rank", SlimeRank.ADMIN.getPower(),
                Lang.helpMenu("Rank",
                    "/rank <name> view",
                    "/rank <name> set <rank>",
                    "/rank list"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, final String[] args) {

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                player.sendMessage(Lang.regMenu("Rank",
                        "Listing ranks:",
                        SlimeRank.getRankNames().toArray(new String[] {})
                ));
                return CommandReturn.EXIT;
            }
        }

        if (args.length == 2) {
            if (args[1].equalsIgnoreCase("view")) {
                SlimePlayer target = this.playerManager.getByName(args[0]);
                if (target == null) {
                    player.sendMessage(Lang.get("Rank", "The player with the name, %s doesn't exist!", args[0]));
                    return CommandReturn.EXIT;
                }

                SlimeRank data = target.getRank();
                player.sendMessage(Lang.get("Rank", "%s's rank is %s.", target.getName(), data.getName()));
                return CommandReturn.EXIT;
            }
        }

        if (args.length == 3) {
            if (args[1].equalsIgnoreCase("set")) {

                SlimeRank rank = SlimeRank.getByName(args[2]);
                if (rank == null) {
                    player.sendMessage(Lang.wrong("Rank", "Unknown rank, %s.", args[2]));
                    return CommandReturn.EXIT;
                }

                SlimePlayer target = this.playerManager.getByName(args[0]);
                if (target == null) {
                    player.sendMessage(Lang.wrong("Rank", "The player with the name, %s doesn't exist!", args[0]));
                    return CommandReturn.EXIT;
                }

                SlimeRank playerRank = player.getRank();
                SlimeRank selectedRank = target.getRank();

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
                this.playerManager.save(target);
                return CommandReturn.EXIT;
            }
        }

        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(SlimePlayer data, String[] args) {
        if (args.length == 1) return PlayerUtil.getOnlinePlayersNames();
        if (args.length == 2) return Arrays.asList("view", "set");
        if (args.length == 3) return SlimeRank.getRankNames();
        return ImmutableList.of();
    }
}
