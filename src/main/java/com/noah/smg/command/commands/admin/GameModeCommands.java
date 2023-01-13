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
        this.setAliases("gmc", "gms", "gmsp", "gma");
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String command, final String[] args) {
        final Player bukkitPlayer = player.getPlayer();
        if (command.equalsIgnoreCase("gamemode") && args.length >= 1) {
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
                bukkitPlayer.sendMessage(Lang.get("GameMode", "Unknown gamemode specified."));
                return CommandReturn.EXIT;
            }
            if (args.length == 2) {
                this.changeGameMode(bukkitPlayer, args[1], newGameMode);
                return CommandReturn.EXIT;
            }
            if (args.length == 3) {
                bukkitPlayer.sendMessage(Lang.get("GameMode", "Too many arguments."));
                return CommandReturn.EXIT;
            }
            this.changeGameMode(bukkitPlayer, newGameMode);
            return CommandReturn.EXIT;
        } else if (command.equalsIgnoreCase("gmc")) {
            if (args.length == 1) {
                this.changeGameMode(bukkitPlayer, args[0], GameMode.CREATIVE);
                return CommandReturn.EXIT;
            }
            this.changeGameMode(bukkitPlayer, GameMode.CREATIVE);
            return CommandReturn.EXIT;
        } else if (command.equalsIgnoreCase("gma")) {
            if (args.length == 1) {
                this.changeGameMode(bukkitPlayer, args[0], GameMode.ADVENTURE);
                return CommandReturn.EXIT;
            }
            this.changeGameMode(bukkitPlayer, GameMode.ADVENTURE);
            return CommandReturn.EXIT;
        } else if (command.equalsIgnoreCase("gms")) {
            if (args.length == 1) {
                this.changeGameMode(bukkitPlayer, args[0], GameMode.SURVIVAL);
                return CommandReturn.EXIT;
            }
            this.changeGameMode(bukkitPlayer, GameMode.SURVIVAL);
            return CommandReturn.EXIT;
        } else {
            if (!command.equalsIgnoreCase("gmsp")) {
                return CommandReturn.EXIT;
            }
            if (args.length == 1) {
                this.changeGameMode(bukkitPlayer, args[0], GameMode.SPECTATOR);
                return CommandReturn.EXIT;
            }
            this.changeGameMode(bukkitPlayer, GameMode.SPECTATOR);
            return CommandReturn.EXIT;
        }
    }

    public void changeGameMode(final Player player, final String name, final GameMode newGameMode) {
        final Player found = Bukkit.getPlayer(name);
        if (found == null) {
            player.sendMessage(Lang.get("GameMode", "Could not find the specified player."));
            return;
        }
        found.setGameMode(newGameMode);
        found.sendMessage(this.gameModeChange(found.getName(), newGameMode, false));
    }

    public void changeGameMode(final Player player, final GameMode newGameMode) {
        player.setGameMode(newGameMode);
        player.sendMessage(this.gameModeChange("your", newGameMode, true));
    }

    public String gameModeChange(final String name, final GameMode gameMode, final boolean personal) {
        return Lang.get("GameMode", "Changed " + ChatColor.YELLOW + name + ChatColor.GRAY + (personal ? "" : "'s") + " gamemode to: " + ChatColor.YELLOW + gameMode.name().toLowerCase());
    }
}
