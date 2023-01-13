package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import org.bukkit.entity.Player;

public class HubCommand extends Command {

    private GameHandler gameHandler;

    public HubCommand(GameHandler gameHandler) {
        super("hub", Lang.get("Hub", "/hub"));
        this.gameHandler = gameHandler;
    }

    @Override
    public CommandReturn execute(PlayerData player, String command, String[] args) {
        if (command.equalsIgnoreCase("hub")) {
            Player bukkitPlayer = player.getPlayer();
            if (player.getFlag(PlayerData.Flags.GAME)) {
                GameLobby lobby = gameHandler.getLobby(player);
                if (lobby == null) {
                    player.setFlag(PlayerData.Flags.GAME, false);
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
        return CommandReturn.EXIT;
    }

    public void send(Player player) {
        player.teleport(ServerConstants.getSpawnLocation());
        player.sendMessage(Lang.get("Transport", "Returned you to the hub."));
    }


}
