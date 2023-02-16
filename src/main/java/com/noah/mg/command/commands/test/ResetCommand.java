package com.noah.mg.command.commands.test;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;

import java.util.List;
import java.util.UUID;

public class ResetCommand extends Command {

    public static final UUID WHITELIST = UUID.fromString("1fa898d9-61ec-4a0c-96f3-0a0a0734ca15");

    public ResetCommand() {
        super("reset", Lang.get("Reset", "What are you trying to reset?"));
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        UUID uuid = data.getUUID();

        return CommandReturn.EXIT;
    }
}
