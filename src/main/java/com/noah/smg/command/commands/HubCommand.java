package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.util.Lang;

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
