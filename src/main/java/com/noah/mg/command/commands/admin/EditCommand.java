package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import org.bukkit.ChatColor;

public class EditCommand extends Command {

    public EditCommand() {
        super("edit", Ranks.BUILDER.getPower(), Lang.get("Edit", "Use '/edit' to toggle edit on and off."));
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {
        boolean edit = player.getFlag(PlayerData.Flags.EDIT);
        player.setFlag(PlayerData.Flags.EDIT, !edit);
        player.sendMessage(Lang.get("Edit", edit ? (ChatColor.RED + "False") : (ChatColor.GREEN + "True")));
        return CommandReturn.EXIT;
    }
}
