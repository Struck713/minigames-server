package com.noah.mg.command.commands;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;

import java.util.Arrays;

public class HubCommand extends Command {

    private PlayerManager playerManager;

    public HubCommand(PlayerManager playerManager) {
        super("hub",
                Arrays.asList("lobby", "leave"),
                Ranks.MEMBER.getPower(),
                Lang.get("Help", "How are you even seeing this?"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        this.playerManager.transport(player);
        return CommandReturn.EXIT;
    }



}
