package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.database.Database;
import com.noah.smg.game.GameHandler;
import com.noah.smg.hub.world.WorldManager;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.Rank;
import com.noah.smg.player.manager.PlayerManager;
import com.noah.smg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

public class StopCommand extends Command {

    private PlayerManager playerManager;
    private GameHandler gameHandler;
    private WorldManager worldManager;
    private Database database;

    public StopCommand(GameHandler gameHandler, WorldManager worldManager, PlayerManager playerManager, Database database) {
        super("stop", Rank.ADMIN.getPower(), Lang.get("Server", "/stop"));
        this.gameHandler = gameHandler;
        this.worldManager = worldManager;
        this.playerManager = playerManager;
        this.database = database;
    }

    @Override
    public CommandReturn execute(final ConnectedPlayer player, final String command, final String[] args) {
        if (command.equalsIgnoreCase("stop")) {
            final String name = player.getPlayer().getName();
            this.playerManager.sendStaffMessage(Rank.HELPER, "Server", ChatColor.WHITE + name + ChatColor.GRAY + " issued a server shutdown.");
            this.playerManager.sendStaffMessage(Rank.HELPER, "Server", ChatColor.WHITE + ChatColor.BOLD.toString() + "Goodbye!");
            for (final ConnectedPlayer playerz : this.playerManager.getConnectedPlayers()) {
                this.playerManager.save(playerz);
                playerz.getPlayer().kickPlayer("The server was shutdown.");
            }
            this.gameHandler.cleanMaps();
            this.gameHandler.cleanEntities();
            this.worldManager.saveWorlds();
            this.database.close();
            Bukkit.shutdown();
            return CommandReturn.EXIT;
        }
        return CommandReturn.EXIT;
    }
}
