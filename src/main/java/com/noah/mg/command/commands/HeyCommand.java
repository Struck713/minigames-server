package com.noah.mg.command.commands;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.SlimePlayer;

public class HeyCommand extends Command {

    public HeyCommand() {
        super("hey");
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        player.toBukkit().chat("hey");
        return CommandReturn.EXIT;
    }
}
