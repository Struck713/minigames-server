package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import org.bukkit.ChatColor;

public class EditCommand extends Command {

    public EditCommand() {
        super("edit", SlimeRank.BUILDER.getPower(), Lang.get("Edit", "Use '/edit' to toggle edit on and off."));
    }

    @Override
    public CommandReturn execute(final SlimePlayer player, final String[] args) {
        boolean edit = player.getFlag(SlimePlayer.Flags.EDIT);
        player.setFlag(SlimePlayer.Flags.EDIT, !edit);
        player.sendMessage(Lang.get("Edit", edit ? (ChatColor.RED + "False") : (ChatColor.GREEN + "True")));
        return CommandReturn.EXIT;
    }
}
