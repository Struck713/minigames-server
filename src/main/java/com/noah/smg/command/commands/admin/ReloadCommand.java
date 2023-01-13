package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.database.Database;
import com.noah.smg.game.GameHandler;
import com.noah.smg.hub.world.WorldManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

public class ReloadCommand extends Command {

    private PlayerDataManager playerManager;
    private GameHandler gameHandler;
    private WorldManager worldManager;
    private Database database;

    public ReloadCommand(GameHandler gameHandler, WorldManager worldManager, PlayerDataManager playerManager, Database database) {
        super("reload", RankData.ADMIN.getPower(), Lang.get("Server", "/reload"));
        this.setAliases("rl", "rel");
        this.gameHandler = gameHandler;
        this.worldManager = worldManager;
        this.playerManager = playerManager;
        this.database = database;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String command, final String[] args) {
        if (command.equalsIgnoreCase("reload")
                || command.equalsIgnoreCase("rl")
                || command.equalsIgnoreCase("rel")) {
            final String name = player.getPlayer().getName();
            this.playerManager.sendStaffMessage(RankData.HELPER, "Server", ChatColor.WHITE + name + ChatColor.GRAY + " issued a server reload.");
            this.playerManager.sendStaffMessage(RankData.HELPER, "Server", ChatColor.WHITE + ChatColor.BOLD.toString() + "Reloading...");
            for (final PlayerData playerz : this.playerManager.getConnectedPlayers()) {
                this.playerManager.save(playerz);
            }
            this.gameHandler.cleanMaps();
            this.gameHandler.cleanEntities();
            this.worldManager.saveWorlds();
            this.database.close();
            Bukkit.reload();
            return CommandReturn.EXIT;
        }
        return CommandReturn.EXIT;
    }
}
