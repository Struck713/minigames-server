package com.noah.mg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.GameManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GameCommand extends Command {
    private GameManager gameManager;

    public GameCommand(GameManager gameManager) {
        super("game", Ranks.MOD.getPower(), Lang.helpMenu("Game",
                "/game list",
                    "/game force",
                    "/game stop",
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

                lobby.broadcastFormatted("%s force started the game.", player.getDisplayName());
                return CommandReturn.EXIT;
            }

            if (args[0].equalsIgnoreCase("stop")) {
                GameLobby lobby = this.getLobby(player);
                if (lobby == null) return CommandReturn.EXIT;

                Game game = lobby.getGame();
                if (game.getState() != Game.State.STARTED) {
                    player.sendMessage(Lang.wrong("Game", "The game has not started yet!"));
                    return CommandReturn.EXIT;
                }

                game.setState(Game.State.ENDED);
                player.sendMessage(Lang.get("Game", "You forced the game to end."));
                return CommandReturn.EXIT;
            }

            if (args[0].equalsIgnoreCase("list")) {
//                java.util.Map<GameItems, GameLobbyCollection> lobbies = this.gameManager.getLobbies();
//                for (GameLobby lobby : lobbies) {
//                    int id = lobby.getId();
//                    Game game = lobby.getGame();
//                    String name = game.getName();
//
//                    String stateName = game.getState().getDisplayedName().toUpperCase();
//                    String players = StringUtils.join(game.getPlayers().stream().map(PlayerData::getName).collect(Collectors.toList()), ", ");
//                    players = ChatColor.WHITE + (players.isEmpty() ? "None" : players);
//
//                    List<String> lobbiesList = games.getOrDefault(name, new ArrayList<>());
//                    lobbiesList.add(Lang.format(" [%s]: %s: %s", Arrays.asList("#" + id, stateName, players), ChatColor.WHITE, ChatColor.GRAY));
//                    games.put(name, lobbiesList);
//                }
//
//                player.sendMessage(Lang.get("Game", "Listing games:"));
//                games.forEach((name, lobby) -> {
//                    player.sendMessage(ChatColor.GRAY + " - " + ChatColor.WHITE + name + ChatColor.GRAY + ":");
//                    lobby.forEach(list -> player.sendMessage("   " + list));
//                });
//
//                games.clear();
                return CommandReturn.EXIT;
            }
        }

        if (args.length >= 2) {
            if (args[0].equalsIgnoreCase("create")) {
                String gameName = StringUtils.join(args, " ", 1, args.length);
                GameItems gameItem = GameItems.from(gameName);
                if (gameItem == null) {
                    player.sendMessage(Lang.wrong("Game", "The game, %s, does not exist.", gameName));
                    return CommandReturn.EXIT;
                }

                GameLobby lobby = this.gameManager.create(gameItem);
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

                lobby.broadcastFormatted("%s force selected the map, %s.", player.getDisplayName(), map.getData().getName());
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
                GameLobby lobby = data.getGame().getLobby();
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
        GameLobby lobby = player.getGame().getLobby();
        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You are currently not in a game!"));
            return null;
        }
        return lobby;
    }

}
