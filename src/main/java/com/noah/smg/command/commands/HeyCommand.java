package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;

public class HeyCommand extends Command {

    public HeyCommand() {
        super("hey");
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        PlayerUtil.broadcast(Lang.get("Hey", "%s said \"Hey\"", player.getName()));
        return CommandReturn.EXIT;
    }
}
