package com.noah.smg.command.commands.admin;

import com.noah.smg.Hub;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class RankCommand extends Command {

    private PlayerDataManager playerManager;

    public RankCommand(PlayerDataManager playerManager) {
        super("rank", RankData.ADMIN.getPower(), Lang.get("Rank", "/rank <set/list> <player> <rank>"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {

        if (args.length == 0) return CommandReturn.HELP;
        if (args.length == 1) return CommandReturn.HELP;
        if (args.length == 2) return CommandReturn.HELP;

        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("set")) {
                PlayerData selected = this.playerManager.getByName(args[1]);
                RankData rank = RankData.getByName(args[2]);
                Player bukkitPlayer = player.getPlayer();
                if (rank == null) {
                    bukkitPlayer.sendMessage(Lang.get("Rank", "Unknown rank."));
                    return CommandReturn.EXIT;
                }
                if (selected == null) {
                    bukkitPlayer.sendMessage(Lang.get("Rank", "Unknown player."));
                    return CommandReturn.EXIT;
                }
                final RankData playerRank = player.getRank();
                final RankData selectedRank = selected.getRank();
                if (playerRank.getPower() < selectedRank.getPower()) {
                    bukkitPlayer.sendMessage(Lang.get("Rank", "You cannot modify this player's rank."));
                    return CommandReturn.EXIT;
                }
                if (playerRank.getPower() < rank.getPower()) {
                    bukkitPlayer.sendMessage(Lang.get("Rank", "You don't have permission to use this rank."));
                    return CommandReturn.EXIT;
                }

                Player selectedBukkit = selected.getPlayer();
                bukkitPlayer.sendMessage(Lang.get("Rank", ChatColor.WHITE + selectedBukkit.getName() + ChatColor.GRAY + " is now " + ChatColor.WHITE + rank.getName() + ChatColor.WHITE + "."));
                selectedBukkit.sendMessage(Lang.get("Rank", "Your rank is now " + ChatColor.WHITE + rank.getName() + ChatColor.WHITE + "."));

                selected.setRank(rank);
                selectedBukkit.updateCommands();

                return CommandReturn.EXIT;
            }
        }

        return CommandReturn.EXIT;
    }
}
