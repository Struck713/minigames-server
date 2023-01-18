package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

public class GameModeCommands extends Command {

    public GameModeCommands() {
        super("gamemode", RankData.ADMIN.getPower(), Lang.get("GameMode", "/gamemode <a|c|sp|s>"));
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {
        if (args.length >= 1) {
            GameMode newGameMode = null;
            final String type = args[0];
            if (type.startsWith("c") || type.equalsIgnoreCase("1")) {
                newGameMode = GameMode.CREATIVE;
            }
            if (type.startsWith("a") || type.equalsIgnoreCase("2")) {
                newGameMode = GameMode.ADVENTURE;
            }
            if (type.startsWith("s") || type.equalsIgnoreCase("0")) {
                newGameMode = GameMode.SURVIVAL;
            }
            if (type.startsWith("sp") || type.equalsIgnoreCase("3")) {
                newGameMode = GameMode.SPECTATOR;
            }
            if (newGameMode == null) {
                player.sendMessage(Lang.get("GameMode", "Unknown gamemode specified."));
                return CommandReturn.EXIT;
            }
            if (args.length == 2) {
                this.changeGameMode(player, args[1], newGameMode);
                return CommandReturn.EXIT;
            }
            if (args.length == 3) {
                player.sendMessage(Lang.get("GameMode", "Too many arguments."));
                return CommandReturn.EXIT;
            }
            this.changeGameMode(player, newGameMode);
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }

    public void changeGameMode(PlayerData player, String name, GameMode newGameMode) {
        final Player found = Bukkit.getPlayer(name);
        if (found == null) {
            player.sendMessage(Lang.get("GameMode", "Could not find the specified player."));
            return;
        }
        found.setGameMode(newGameMode);
        found.sendMessage(this.gameModeChange(found.getName(), newGameMode, false));
    }

    public void changeGameMode(PlayerData player, GameMode newGameMode) {
        player.toBukkit().setGameMode(newGameMode);
        player.sendMessage(this.gameModeChange("your", newGameMode, true));
    }

    public String gameModeChange(String name, GameMode gameMode, boolean personal) {
        return Lang.get("GameMode", "Changed " + ChatColor.YELLOW + name + ChatColor.GRAY + (personal ? "" : "'s") + " gamemode to: " + ChatColor.YELLOW + gameMode.name().toLowerCase());
    }
}
