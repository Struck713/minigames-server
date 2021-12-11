package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class GameJoinCommand extends Command {

    private GameHandler gameHandler;
    private String gameName;

    public GameJoinCommand(GameHandler gameHandler, String gameName) {
        super(gameName);
        this.gameHandler = gameHandler;
        this.gameName = gameName;
    }

    @Override
    public CommandReturn execute(ConnectedPlayer player, String command, String[] args) {
        if (command.startsWith(gameName)) {
            Player bukkitPlayer = player.getPlayer();
            ArrayList<GameLobby> found = gameHandler.search(gameName);
            if (found.size() <= 0) {
                bukkitPlayer.sendMessage(Lang.get("Game", ChatColor.RED + "There are no available lobbies for this game!"));
                return CommandReturn.EXIT;
            }
            GameLobby first = found.get(0);
            first.join(player);
            return CommandReturn.EXIT;
        }
        return CommandReturn.EXIT;
    }
}
