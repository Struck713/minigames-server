package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.map.Map;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameCommand extends Command {
    private GameHandler gameHandler;

    public GameCommand(final GameHandler gameHandler) {
        super("game", RankData.ADMIN.getPower(), Lang.helpMenu("Game",
                "/game force",
                      "/game map <mapName>"));
        this.gameHandler = gameHandler;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String command, final String[] args) {
        if (command.equalsIgnoreCase("game")) {
            Player bukkitPlayer = player.getPlayer();
            if (args.length == 1) {
                if (args[0].equalsIgnoreCase("force")) {
                    GameLobby lobby = gameHandler.getLobby(player);
                    if (lobby == null) {
                        bukkitPlayer.sendMessage(Lang.get("Game", ChatColor.RED + "You are currently not in a game!"));
                        return CommandReturn.EXIT;
                    }
                    if (lobby.force(10)) {
                        bukkitPlayer.sendMessage(Lang.get("Game", ChatColor.RED + "The game has already been forced."));
                        return CommandReturn.EXIT;
                    }
                    lobby.broadcast(player.getDisplayName() + ChatColor.GRAY + " force started the game.");
                    return CommandReturn.EXIT;
                }
            }
            if (args.length == 2) {
                if (args[0].equalsIgnoreCase("map")) {
                    String mapName = args[1];
                    GameLobby lobby = gameHandler.getLobby(player);
                    if (lobby == null) {
                        bukkitPlayer.sendMessage(Lang.get("Game", ChatColor.RED + "You are currently not in a game!"));
                        return CommandReturn.EXIT;
                    }
                    Map map = lobby.getMapManager().getByName(mapName);
                    if (map == null) {
                        bukkitPlayer.sendMessage(Lang.get("Game", ChatColor.RED + "You are currently not in a game!"));
                        return CommandReturn.EXIT;
                    }
                    lobby.broadcast(player.getDisplayName() + ChatColor.GRAY + " force selected the map, " + ChatColor.WHITE + map.getName() + ChatColor.GRAY + ".");
                    lobby.forceMap(map);
                }
            }
        }

        return CommandReturn.HELP;
    }
}
