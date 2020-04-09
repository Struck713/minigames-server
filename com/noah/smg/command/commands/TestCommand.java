package com.noah.smg.command.commands;

import com.noah.smg.Hub;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.Rank;
import com.noah.smg.util.Lang;

public class TestCommand extends Command {
    private Hub plugin;

    public TestCommand(final Hub plugin) {
        super("test", Rank.ADMIN.getPower(), Lang.get("Test", "/test"));
        this.plugin = plugin;
    }

    @Override
    public CommandReturn execute(final ConnectedPlayer player, final String command, final String[] args) {
        if (command.equalsIgnoreCase("test")) {
            return CommandReturn.EXIT;
        }
        return CommandReturn.EXIT;
    }
}
