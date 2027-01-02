package com.noah.mg.command.commands.admin;

import com.google.common.collect.ImmutableList;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.GameManager;
import com.noah.mg.game.map.MapInformation;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class GameCommand extends Command {
    private GameManager gameManager;

    public GameCommand(GameManager gameManager) {
        super("game", SlimeRank.MOD.getPower(), Lang.helpMenu("Game",
                "/game list",
                    "/game force",
                    "/game stop",
                    "/game map <map>",
                    "/game create <game>"));
        this.gameManager = gameManager;
    }

    @Override
    public CommandReturn execute(final SlimePlayer player, final String[] args) {
        if (args.length == 0) return CommandReturn.HELP;

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("force")) {
                GameLobby lobby = this.getLobby(player);
                if (lobby == null) return CommandReturn.EXIT;

                switch (lobby.force(10)) {
                    case FORCED -> lobby.broadcastFormatted("%s force started the game.", player.getDisplayName());
                    case ALREADY_FORCED -> player.sendMessage(Lang.wrong("Game", "The game has already been forced."));
                    case NOT_ENOUGH_PLAYERS -> player.sendMessage(Lang.wrong("Game", "This game needs at least %s to start.",
                            Lang.number(lobby.getGame().getMinPlayers(), "player")));
                    case NO_MAPS -> player.sendMessage(Lang.wrong("Game", "This game has no maps to play on."));
                }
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
                List<String> lobbies = this.gameManager.getLobbies().values().stream()
                        .flatMap(Collection::stream)
                        .map(GameCommand::describe)
                        .sorted()
                        .toList();
                player.sendMessage(Lang.regMenu("Game", "Current lobbies:", lobbies));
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
                MapInformation map = lobby.getMapStore().getByName(mapName);
                if (map == null) {
                    player.sendMessage(Lang.wrong("Game", "The map, %s, does not exist.", mapName));
                    return CommandReturn.EXIT;
                }

                lobby.broadcastFormatted("%s force selected the map, %s.", player.getDisplayName(), map.getName());
                lobby.forceMap(map);
                return CommandReturn.EXIT;
            }
        }

        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(SlimePlayer data, String[] args) {
        if (args.length == 1) return Arrays.asList("map", "force", "create", "list", "stop");
        if (args.length >= 2) {
            if (args[0].equalsIgnoreCase("map")) {
                Game game = data.getGame();
                if (game == null) return ImmutableList.of("reload");
                return game.getLobby().getMapStore()
                        .getMaps()
                        .stream()
                        .map(MapInformation::getName)
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("create")) return GameItems.asList();
        }
        return ImmutableList.of();
    }

    private static String describe(GameLobby lobby) {
        Game game = lobby.getGame();
        return ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + ": " + game.getState().getName()
                + ", " + game.getPlayers().size() + "/" + game.getMaxPlayers() + " players";
    }

    private GameLobby getLobby(SlimePlayer player) {
        if (!player.isGame()) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "You are currently not in a game!"));
            return null;
        }
        return player.getGame().getLobby();
    }

}
