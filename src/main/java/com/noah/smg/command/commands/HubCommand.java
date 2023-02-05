package com.noah.smg.command.commands;

import com.noah.smg.ServerConstants;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.Game;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.GameManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bukkit.entity.Player;

public class HubCommand extends Command {

    public HubCommand() {
        super("hub", Lang.get("Hub", "/hub"));
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        Player bukkitPlayer = player.toBukkit();
        if (player.isGame()) {
            GameLobby lobby = player.getGame().getLobby();
            if (lobby == null) {
                send(bukkitPlayer);
                return CommandReturn.EXIT;
            }
            lobby.leave(player);
            bukkitPlayer.sendMessage(Lang.get("Transport", "Returned you to the hub."));
            return CommandReturn.EXIT;
        }
        send(bukkitPlayer);
        return CommandReturn.EXIT;
    }

    public void send(Player player) {
        player.teleport(ServerConstants.getSpawnLocation());
        player.sendMessage(Lang.get("Transport", "Returned you to the hub."));
    }


}
