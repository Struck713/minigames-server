package com.noah.smg;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.noah.smg.command.CommandListener;
import com.noah.smg.command.commands.GameJoinCommand;
import com.noah.smg.command.commands.HelpCommand;
import com.noah.smg.command.commands.HubCommand;
import com.noah.smg.command.commands.admin.*;
import com.noah.smg.command.commands.test.ParseCommand;
import com.noah.smg.command.commands.test.TestCommand;
import com.noah.smg.database.Database;
import com.noah.smg.game.GameHandler;
import com.noah.smg.hub.GameInventory;
import com.noah.smg.hub.listeners.ListPingListener;
import com.noah.smg.hub.log.LogManager;
import com.noah.smg.hub.world.WorldManager;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.level.LevelUpdater;
import com.noah.smg.player.listeners.*;
import com.noah.smg.scoreboard.ScoreboardUpdater;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.DateFormat;

public class Hub extends JavaPlugin {

    public static final Gson GSON = new GsonBuilder().create();

    private PlayerDataManager playerManager;
    private GameHandler gameHandler;

    private CommandListener commandListener;
    private WorldManager worldManager;
    private LogManager logManager;
    private UUIDManager uuidManager;

    private Database database;

    @Override
    public void onEnable() {

        this.database = new Database(this, "database", "06Kzgl3qLFbcVCXS");

        this.playerManager = new PlayerDataManager(this.database);
        this.logManager = new LogManager(this.database);
        this.worldManager = new WorldManager();
        this.uuidManager = new UUIDManager(this.database);
        this.commandListener = new CommandListener(this.playerManager, this.logManager);

        this.gameHandler = new GameHandler(this, this.playerManager);

        new ScoreboardUpdater(this.gameHandler, this.playerManager).runTaskTimer(this, 0L, 20L);
        new LevelUpdater(this.playerManager).runTaskTimer(this, 0l, 100l);

        this.registerCommands();
        this.registerListeners();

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
        this.commandListener.register(new EditCommand());
        this.commandListener.register(new GameCommand(this.gameHandler));
        this.commandListener.register(new CoinCommand(this.playerManager));
        this.commandListener.register(new WorldCommand(this.worldManager));
        this.commandListener.register(new RankCommand(this.playerManager));
        this.commandListener.register(new StopCommand(this.gameHandler, this.worldManager, this.playerManager, this.database));
        this.commandListener.register(new ReloadCommand(this.gameHandler, this.worldManager, this.playerManager, this.database));
        this.commandListener.register(new LogCommand(this.logManager, this.uuidManager));
        this.commandListener.register(new GameModeCommands());

        //player
        this.commandListener.register(new GameJoinCommand(this.gameHandler, "tnt"));
        this.commandListener.register(new HelpCommand());
        this.commandListener.register(new HubCommand(this.gameHandler));

        //test
        this.commandListener.register(new TestCommand(this));
        this.commandListener.register(new ParseCommand());

    }

    public void registerListeners() {

        this.registerEvents(new PlayerLoginListener(this.playerManager, this.uuidManager, this.gameHandler));
        this.registerEvents(new PlayerChatListener(this.gameHandler, this.playerManager, this.logManager));
        this.registerEvents(new PlayerHealListener(this.playerManager));
        this.registerEvents(new PlayerEditListener(this.playerManager));
        this.registerEvents(new PlayerFallOffListener(this.playerManager));

        final GameInventory gameInventory = new GameInventory(this, this.gameHandler, this.playerManager);
        this.registerEvents(new PlayerItemListener(this.playerManager, gameInventory));

        this.registerEvents(this.commandListener);
        this.registerEvents(new ListPingListener());
    }

    public void registerEvents(final Listener listener) {
        final PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(listener, this);
    }
}
