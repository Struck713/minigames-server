package com.noah.mg.hub;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;

import java.util.Arrays;

public class HubCommand extends Command {

    private PlayerTransport playerTransport;

    public HubCommand(PlayerTransport playerTransport) {
        super("hub",
                Arrays.asList("lobby", "leave"),
                SlimeRank.MEMBER.getPower(),
                Lang.get("Help", "How are you even seeing this?"));
        this.playerTransport = playerTransport;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        this.playerTransport.sendToHub(player);
        return CommandReturn.EXIT;
    }



}
