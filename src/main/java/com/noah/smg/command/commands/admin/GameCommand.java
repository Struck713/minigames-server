package com.noah.smg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.Game;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.map.Map;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.util.StringUtil;
import org.checkerframework.checker.units.qual.A;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SortedSet;
import java.util.stream.Collectors;

public class GameCommand extends Command {
    private GameHandler gameHandler;

    public GameCommand(final GameHandler gameHandler) {
        super("game", RankData.ADMIN.getPower(), Lang.helpMenu("Game",
                "/game list",
                    "/game force",
                    "/game map <map>",
                    "/game create <game>"));
        this.gameHandler = gameHandler;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {

        if (args.length == 0) return CommandReturn.HELP;

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("force")) {

                GameLobby lobby = this.getLobby(player);
                if (lobby == null) return CommandReturn.EXIT;

                if (lobby.force(10)) {
                    player.sendMessage(Lang.get("Game", ChatColor.RED + "The game has already been forced."));
                    return CommandReturn.EXIT;
                }
                lobby.broadcast(player.getDisplayName() + ChatColor.GRAY + " force started the game.");
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("list")) {
                List<GameLobby> lobbies = this.gameHandler.getLobbies();
                player.sendMessage(Lang.regMenu(
                        "Game",
                        "Listing games:",
                        lobbies.stream()
                                .map(lobby -> lobby.getName() + ChatColor.WHITE + ": " + StringUtils.join(lobby.getGame()
                                        .getPlayers()
                                        .stream()
                                        .map(PlayerData::getName)
                                        .collect(Collectors.toList()), ", ")
                                ).toArray(String[]::new)
                ));
                return CommandReturn.EXIT;
            }
        }

        if (args.length >= 2) {

            if (args[0].equalsIgnoreCase("create")) {
                String gameName = StringUtils.join(args, " ", 1, args.length);
                GameLobby lobby = this.gameHandler.createLobby(gameName);
                if (lobby == null) {
                    player.sendMessage(Lang.get("Game", ChatColor.RED + "That game does not exist: " + ChatColor.WHITE + gameName));
                    return CommandReturn.EXIT;
                }

                player.sendMessage(Lang.get("Game", "Generated new lobby: " + ChatColor.WHITE + lobby.getName()));
                return CommandReturn.EXIT;
            }

            if (args[0].equalsIgnoreCase("map")) {

                GameLobby lobby = this.getLobby(player);
                if (lobby == null) return CommandReturn.EXIT;

                String mapName = StringUtils.join(args, " ", 1, args.length);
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

        if (args.length == 1) return Arrays.asList("map", "force", "create", "list");
        if (args.length >= 2) {
            if (args[0].equalsIgnoreCase("map")) {
                GameLobby lobby = this.gameHandler.getLobby(data);
                if (lobby == null) return ImmutableList.of();
                return lobby.getMapManager()
                        .getMaps()
                        .stream()
                        .map(map -> map.getData().getName())
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("create")) return GameItems.asList();
        }

        return ImmutableList.of();
    }

    private GameLobby getLobby(PlayerData player) {
        GameLobby lobby = gameHandler.getLobby(player);
        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You are currently not in a game!"));
            return null;
        }
        return lobby;
    }

}
