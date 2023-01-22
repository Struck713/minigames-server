package com.noah.smg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.map.Map;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GameCommand extends Command {
    private GameHandler gameHandler;

    public GameCommand(final GameHandler gameHandler) {
        super("game", RankData.ADMIN.getPower(), Lang.helpMenu("Game",
                "/game force",
                      "/game map <mapName>"));
        this.gameHandler = gameHandler;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {

        if (args.length == 0) return CommandReturn.HELP;

        GameLobby lobby = gameHandler.getLobby(player);
        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You are currently not in a game!"));
            return CommandReturn.EXIT;
        }

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("force")) {
                if (lobby.force(10)) {
                    player.sendMessage(Lang.get("Game", ChatColor.RED + "The game has already been forced."));
                    return CommandReturn.EXIT;
                }
                lobby.broadcast(player.getDisplayName() + ChatColor.GRAY + " force started the game.");
                return CommandReturn.EXIT;
            }
        }

        if (args.length >= 2) {
            if (args[0].equalsIgnoreCase("map")) {
                StringBuilder builder = new StringBuilder();
                for (int i = 1; i < args.length; i++) builder.append(args[i] + " ");
                builder.trimToSize();

                String mapName = builder.toString();
                Map map = lobby.getMapManager().getByName(mapName);
                if (map == null) {
                    player.sendMessage(Lang.get("Game", ChatColor.RED + "That map does not exist: " + ChatColor.WHITE + mapName));
                    return CommandReturn.EXIT;
                }

                lobby.broadcast(player.getDisplayName() + ChatColor.GRAY + " force selected the map, " + ChatColor.WHITE + map.getData().getName() + ChatColor.GRAY + ".");
                lobby.forceMap(map);
            }
        }

        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(PlayerData data, String[] args) {
        GameLobby lobby = gameHandler.getLobby(data);
        if (lobby == null) return ImmutableList.of();

        if (args.length == 1) return Arrays.asList("force", "map");
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("map")) {
                return lobby.getMapManager()
                        .getMaps()
                        .stream()
                        .map(map -> map.getData().getName())
                        .collect(Collectors.toList());
            }
        }

        return ImmutableList.of();
    }
}
