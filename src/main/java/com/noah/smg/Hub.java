package com.noah.smg;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.noah.smg.command.CommandManager;
import com.noah.smg.command.commands.GameJoinCommand;
import com.noah.smg.command.commands.HelpCommand;
import com.noah.smg.command.commands.HeyCommand;
import com.noah.smg.command.commands.HubCommand;
import com.noah.smg.command.commands.admin.*;
import com.noah.smg.command.commands.test.ParseCommand;
import com.noah.smg.command.commands.test.TestCommand;
import com.noah.smg.database.Database;
import com.noah.smg.game.GameHandler;
import com.noah.smg.game.portal.GameLeavePortal;
import com.noah.smg.game.portal.GamePortal;
import com.noah.smg.hub.GameInventory;
import com.noah.smg.hub.GameItems;
import com.noah.smg.hub.listeners.ListPingListener;
import com.noah.smg.hub.log.LogManager;
import com.noah.smg.hub.world.WorldManager;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.PlayerVisibilityManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.updater.LevelUpdater;
import com.noah.smg.player.listeners.PlayerChatListener;
import com.noah.smg.player.listeners.PlayerEditListener;
import com.noah.smg.player.listeners.PlayerHubListener;
import com.noah.smg.player.listeners.PlayerLoginListener;
import com.noah.smg.scoreboard.ScoreboardUpdater;
import com.noah.smg.util.ServerConstants;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public class Hub extends JavaPlugin {

    public static final Gson GSON = new GsonBuilder().create();

    private PlayerDataManager playerManager;
    private PlayerVisibilityManager visibilityManager;
    private GameHandler gameHandler;

    private CommandManager commandManager;
    private WorldManager worldManager;
    private LogManager logManager;
    private UUIDManager uuidManager;

    private GameInventory gameInventory;

    private Database database;

    @Override
    public void onEnable() {
        this.database = new Database(this, "database", "06Kzgl3qLFbcVCXS");

        this.playerManager = new PlayerDataManager(this.database);
        this.logManager = new LogManager(this, this.database);
        this.worldManager = new WorldManager(this);
        this.uuidManager = new UUIDManager(this.database);
        this.commandManager = new CommandManager(this, this.playerManager, this.logManager);

        this.gameHandler = new GameHandler(this, this.playerManager, this.logManager);
        this.visibilityManager = new PlayerVisibilityManager(this, this.gameHandler, this.playerManager);
        this.gameHandler.setVisibilityManager(this.visibilityManager);

        this.gameInventory = new GameInventory(this, this.gameHandler, this.playerManager);

        new ScoreboardUpdater(this.gameHandler, this.playerManager).runTaskTimer(this, 0L, 20L);
        new LevelUpdater(this.playerManager).runTaskTimer(this, 0l, 100l);

        this.registerCommands();
        this.registerListeners();
        this.registerPortals();

        final PluginManager pluginManager = Bukkit.getPluginManager();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            pluginManager.callEvent(new PlayerJoinEvent(player, ""));
        }
    }

    @Override
    public void onDisable() {
        this.gameHandler.cleanMaps();
        this.gameHandler.cleanEntities();
        this.worldManager.saveWorlds();
        this.database.close();
    }

    public void registerCommands() {

        //admin
        this.commandManager.register(new EditCommand());
        this.commandManager.register(new GameCommand(this.gameHandler));
        this.commandManager.register(new CoinCommand(this.playerManager));
        this.commandManager.register(new WorldCommand(this.worldManager));
        this.commandManager.register(new RankCommand(this.playerManager));
        //this.commandManager.register(new StopCommand(this.gameHandler, this.worldManager, this.playerManager, this.database));
        //this.commandManager.register(new ReloadCommand(this.gameHandler, this.worldManager, this.playerManager, this.database));
        this.commandManager.register(new LogCommand(this.logManager, this.uuidManager));
        this.commandManager.register(new GameModeCommands());

        //player
        this.commandManager.register(new GameJoinCommand(this.gameHandler, "tnt"));
        this.commandManager.register(new HelpCommand());
        this.commandManager.register(new HubCommand(this.gameHandler));
        this.commandManager.register(new HeyCommand());

        //test
        this.commandManager.register(new TestCommand(this));
        this.commandManager.register(new ParseCommand());

    }

    public void registerListeners() {
        this.registerEvents(new PlayerLoginListener(this.playerManager, this.uuidManager, this.gameHandler, this.logManager, this.visibilityManager));
        this.registerEvents(new PlayerChatListener(this.gameHandler, this.playerManager, this.logManager));
        this.registerEvents(new PlayerHubListener(this.playerManager, this.gameInventory));
        this.registerEvents(new PlayerEditListener(this.playerManager));

        this.registerEvents(this.commandManager);
        this.registerEvents(new ListPingListener());
    }

    public void registerPortals() {
        new GamePortal(GameItems.TNTTAG, new Location(ServerConstants.getHubWorld(), 8.5, 66, 14.5, 90.0f, 0.0f), this.gameHandler, this.playerManager, this.gameInventory).loop(this);
        new GamePortal(GameItems.MAZE_RUNNER, new Location(ServerConstants.getHubWorld(), -7.5, 66, 14.5, -90f, 0f), this.gameHandler, this.playerManager, this.gameInventory).setActive(false).loop(this);
        new GamePortal(GameItems.GULAG, new Location(ServerConstants.getHubWorld(), 8.5, 66, 26.5, 90f, 0f), this.gameHandler, this.playerManager, this.gameInventory).loop(this);
        new GamePortal(GameItems.BOAT_RACE, new Location(ServerConstants.getHubWorld(), -7.5, 66, 26.5, -90f, 0f), this.gameHandler, this.playerManager, this.gameInventory).loop(this);
        new GameLeavePortal(new Location(ServerConstants.getHubWorld(), -6.5, 66.0, 0.5, -90.0f, 0.0f), this.gameHandler, this.playerManager).loop(this);
    }

    public void registerEvents(final Listener listener) {
        final PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(listener, this);
    }
}
