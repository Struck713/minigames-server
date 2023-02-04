package com.noah.smg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.Game;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.GameManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class GameCommand extends Command {
    private GameManager gameManager;

    public GameCommand(GameManager gameManager) {
        super("game", Ranks.MOD.getPower(), Lang.helpMenu("Game",
                "/game list",
                    "/game force",
                    "/game map <map>",
                    "/game create <game>"));
        this.gameManager = gameManager;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {
        if (args.length == 0) return CommandReturn.HELP;

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("force")) {
                GameLobby lobby = this.getLobby(player);
                if (lobby == null) return CommandReturn.EXIT;

                if (lobby.force(10)) {
                    player.sendMessage(Lang.wrong("Game", "The game has already been forced."));
                    return CommandReturn.EXIT;
                }
                lobby.broadcast("%s force started the game.", player.getDisplayName());
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("list")) {
                List<GameLobby> lobbies = this.gameManager.getLobbies();
                java.util.Map<String, List<String>> games = new HashMap<>();
                for (GameLobby lobby : lobbies) {
                    int id = lobby.getId();
                    Game game = lobby.getGame();
                    String name = game.getName();

                    String stateName = game.getState().getDisplayedName().toUpperCase();
                    String players = StringUtils.join(game.getPlayers().stream().map(PlayerData::getName).collect(Collectors.toList()), ", ");
                    players = ChatColor.WHITE + (players.isEmpty() ? "None" : players);

                    List<String> lobbiesList = games.getOrDefault(name, new ArrayList<>());
                    lobbiesList.add(Lang.format(" [%s]: %s: %s", Arrays.asList("#" + id, stateName, players), ChatColor.WHITE, ChatColor.GRAY));
                    games.put(name, lobbiesList);
                }

                player.sendMessage(Lang.get("Game", "Listing games:"));
                games.forEach((name, lobby) -> {
                    player.sendMessage(ChatColor.GRAY + " - " + ChatColor.WHITE + name + ChatColor.GRAY + ":");
                    lobby.forEach(list -> player.sendMessage("   " + list));
                });

                games.clear();
                return CommandReturn.EXIT;
            }
        }

        if (args.length >= 2) {
            if (args[0].equalsIgnoreCase("create")) {
                String gameName = StringUtils.join(args, " ", 1, args.length);
                GameLobby lobby = this.gameManager.createLobby(gameName);
                if (lobby == null) {
                    player.sendMessage(Lang.wrong("Game", "The game, %s, does not exist.", gameName));
                    return CommandReturn.EXIT;
                }
                player.sendMessage(Lang.get("Game", "Generated new lobby: %s", lobby.getName()));
                return CommandReturn.EXIT;
            }

            if (args[0].equalsIgnoreCase("map")) {
                GameLobby lobby = this.getLobby(player);
                if (lobby == null) return CommandReturn.EXIT;

                String mapName = StringUtils.join(args, " ", 1, args.length);
                Map map = lobby.getMapManager().getByName(mapName);
                if (map == null) {
                    player.sendMessage(Lang.wrong("Game", "The map, %s, does not exist.", mapName));
                    return CommandReturn.EXIT;
                }

                lobby.broadcast("%s force selected the map, %s.", player.getDisplayName(), map.getData().getName());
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
                GameLobby lobby = this.gameManager.getLobby(data);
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
        GameLobby lobby = gameManager.getLobby(player);
        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You are currently not in a game!"));
            return null;
        }
        return lobby;
    }

}
