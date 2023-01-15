package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.database.Database;
import com.noah.smg.game.GameHandler;
import com.noah.smg.hub.world.WorldManager;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.Arrays;

public class ReloadCommand extends Command {

    private PlayerDataManager playerManager;
    private GameHandler gameHandler;
    private WorldManager worldManager;
    private Database database;

    public ReloadCommand(GameHandler gameHandler, WorldManager worldManager, PlayerDataManager playerManager, Database database) {
        super("reload", Arrays.asList("rl", "rel"), RankData.ADMIN.getPower(), Lang.get("Server", "/reload"));
        this.gameHandler = gameHandler;
        this.worldManager = worldManager;
        this.playerManager = playerManager;
        this.database = database;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        return this.executeConsole(player.getPlayer(), args);
    }

    @Override
    public CommandReturn executeConsole(CommandSender sender, String[] args) {
        String name = sender.getName();
        this.playerManager.sendStaffMessage(RankData.HELPER, "Server", ChatColor.WHITE + name + ChatColor.GRAY + " issued a server reload.");
        this.playerManager.sendStaffMessage(RankData.HELPER, "Server", ChatColor.WHITE + ChatColor.BOLD.toString() + "Reloading...");
        this.playerManager.getConnectedPlayers().forEach(this.playerManager::save);

        this.gameHandler.cleanMaps();
        this.gameHandler.cleanEntities();
        this.worldManager.saveWorlds();
        this.database.close();

        Bukkit.reload();
        return CommandReturn.EXIT;
    }
}
