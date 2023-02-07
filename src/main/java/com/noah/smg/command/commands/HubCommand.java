package com.noah.smg.command.commands;

import com.noah.smg.ServerConstants;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.Game;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.GameManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class HubCommand extends Command {

    public HubCommand() {
        super("hub",
                Arrays.asList("lobby", "leave"),
                Ranks.MEMBER.getPower(),
                Lang.get("Help", "How are you even seeing this?"));
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        PlayerUtil.transport(player, null);
        return CommandReturn.EXIT;
    }



}
