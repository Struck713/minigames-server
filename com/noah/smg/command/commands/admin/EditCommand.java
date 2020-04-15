package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.Rank;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class EditCommand extends Command {
    public EditCommand() {
        super("edit", Rank.ADMIN.getPower(), Lang.get("Edit", "Use '/edit' to toggle edit on and off."));
    }

    @Override
    public CommandReturn execute(final ConnectedPlayer player, final String command, final String[] args) {
        if (command.equalsIgnoreCase("edit")) {
            final Player bukkitPlayer = player.getPlayer();
            final boolean edit = player.isEdit();
            bukkitPlayer.sendMessage(Lang.get("Edit", edit ? (ChatColor.RED + "False") : (ChatColor.GREEN + "True")));
            player.setEdit(!edit);
        }
        return CommandReturn.EXIT;
    }
}
