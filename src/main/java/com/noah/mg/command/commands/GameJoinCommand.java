package com.noah.mg.command.commands;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.GameLobbyCollection;
import com.noah.mg.game.GameManager;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;
import org.bukkit.entity.Player;

public class GameJoinCommand extends Command {

    private PlayerManager playerManager;
    private GameManager gameManager;
    private GameItems gameItem;

    public GameJoinCommand(PlayerManager playerManager, GameManager gameManager, GameItems gameItem) {
        super(gameItem.getName().replaceAll(" ", "").toLowerCase(ServerConstants.LOCALE));
        this.playerManager = playerManager;
        this.gameManager = gameManager;
        this.gameItem = gameItem;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        Player bukkitPlayer = player.toBukkit();
        GameLobbyCollection found = this.gameManager.findAll(this.gameItem);
        if (found.isEmpty()) {
            bukkitPlayer.sendMessage(Lang.wrong("Game", "There are no available lobbies for this game!"));
            return CommandReturn.EXIT;
        }
        GameLobby first = found.get(0);
        this.playerManager.transport(player, first);
        return CommandReturn.EXIT;
    }
}
