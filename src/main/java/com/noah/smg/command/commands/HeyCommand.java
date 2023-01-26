package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.List;

public class HeyCommand extends Command {

    public HeyCommand() {
        super("hey");
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        PlayerUtil.broadcast(Lang.get("Hey", ChatColor.WHITE + player.getName() + ChatColor.GRAY + " said \"Hey\""));
        return CommandReturn.EXIT;
    }
}
