package com.noah.smg.command.commands;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.GameManager;
import com.noah.smg.game.GameLobby;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bukkit.entity.Player;

import java.util.List;

public class GameJoinCommand extends Command {

    private GameManager gameManager;
    private String gameName;

    public GameJoinCommand(GameManager gameManager, String gameName) {
        super(gameName);
        this.gameManager = gameManager;
        this.gameName = gameName;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        Player bukkitPlayer = player.toBukkit();
        List<GameLobby> found = gameManager.search(gameName);
        if (found.isEmpty()) {
            bukkitPlayer.sendMessage(Lang.wrong("Game", "There are no available lobbies for this game!"));
            return CommandReturn.EXIT;
        }
        GameLobby first = found.get(0);
        first.join(player);
        return CommandReturn.EXIT;
    }
}
