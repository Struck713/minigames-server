package com.noah.mg.command.commands;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;

import java.util.Arrays;

public class HubCommand extends Command {

    private PlayerManager playerManager;

    public HubCommand(PlayerManager playerManager) {
        super("hub",
                Arrays.asList("lobby", "leave"),
                SlimeRank.MEMBER.getPower(),
                Lang.get("Help", "How are you even seeing this?"));
        this.playerManager = playerManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        this.playerManager.transport(player);
        return CommandReturn.EXIT;
    }



}
