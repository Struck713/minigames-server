package com.noah.smg.command.commands;

import com.noah.smg.ServerConstants;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.GameLobbyCollection;
import com.noah.smg.game.GameManager;
import com.noah.smg.game.GameItems;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bukkit.entity.Player;

public class GameJoinCommand extends Command {

    private GameManager gameManager;
    private GameItems gameItem;

    public GameJoinCommand(GameManager gameManager, GameItems gameItem) {
        super(gameItem.getName().replaceAll(" ", "").toLowerCase(ServerConstants.LOCALE));
        this.gameManager = gameManager;
        this.gameItem = gameItem;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        Player bukkitPlayer = player.toBukkit();
        GameLobbyCollection found = this.gameManager.search(this.gameItem);
        if (found.isEmpty()) {
            bukkitPlayer.sendMessage(Lang.wrong("Game", "There are no available lobbies for this game!"));
            return CommandReturn.EXIT;
        }
        GameLobby first = found.get(0);
        first.join(player);
        return CommandReturn.EXIT;
    }
}
