package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class EditCommand extends Command {

    public EditCommand() {
        super("edit", RankData.ADMIN.getPower(), Lang.get("Edit", "Use '/edit' to toggle edit on and off."));
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {
        final Player bukkitPlayer = player.getPlayer();
        final boolean edit = player.getFlag(PlayerData.Flags.EDIT);
        bukkitPlayer.sendMessage(Lang.get("Edit", edit ? (ChatColor.RED + "False") : (ChatColor.GREEN + "True")));
        player.setFlag(PlayerData.Flags.EDIT, !edit);
        return CommandReturn.EXIT;
    }
}
