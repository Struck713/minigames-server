package com.noah.mg.command.commands;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;

public class MinesweeperCommand extends Command {

    public MinesweeperCommand() {
        super("minesweeper", Lang.get("Minesweeper", "/minesweeper"));
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        return null;
    }
}
