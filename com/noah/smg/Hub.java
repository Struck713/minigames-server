package com.noah.smg;

import com.noah.smg.command.CommandListener;
import com.noah.smg.command.commands.*;
import com.noah.smg.command.commands.overwrites.ReloadCommand;
import com.noah.smg.command.commands.overwrites.StopCommand;
import com.noah.smg.game.GameHandler;
import com.noah.smg.hub.GameInventory;
import com.noah.smg.hub.listeners.ListPingListener;
import com.noah.smg.hub.world.WorldManager;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.listeners.*;
import com.noah.smg.scoreboard.ScoreboardUpdater;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public class Hub extends JavaPlugin {
    private final PluginManager pluginManager;
    private PlayerManager playerManager;
    private GameHandler gameHandler;
    private CommandListener commandListener;
    private WorldManager worldManager;

    public Hub() {
        this.pluginManager = Bukkit.getPluginManager();
    }

    public void onEnable() {
        this.playerManager = new PlayerManager();
        this.gameHandler = new GameHandler(this, this.playerManager);
        this.commandListener = new CommandListener(this.playerManager);
        this.worldManager = new WorldManager();
        new ScoreboardUpdater(this.gameHandler, this.playerManager).runTaskTimer(this, 0L, 20L);

        this.registerCommands();
        this.registerListeners();

        for (final Player player : Bukkit.getOnlinePlayers()) {
            this.pluginManager.callEvent(new PlayerJoinEvent(player, ""));
        }
    }

    public void onDisable() {
        this.gameHandler.cleanMaps();
        this.gameHandler.cleanEntities();
        this.worldManager.saveWorlds();
    }

    public void registerCommands() {
        this.commandListener.register(new EditCommand());
        this.commandListener.register(new GameCommand(this.gameHandler));
        this.commandListener.register(new CoinCommand(this.playerManager));
        this.commandListener.register(new WorldCommand(this.worldManager));
        this.commandListener.register(new RankCommand(this.playerManager));

        this.commandListener.register(new StopCommand(this.gameHandler, this.worldManager, this.playerManager));
        this.commandListener.register(new ReloadCommand(this.gameHandler, this.worldManager, this.playerManager));

        this.commandListener.register(new GameModeCommands());
        this.commandListener.register(new TestCommand(this));
        this.commandListener.register(new ParseCommand());

        this.commandListener.register(new GameJoinCommand(this.gameHandler, "tnt"));

    }

    public void registerListeners() {

        this.registerEvents(new PlayerLoginListener(this.playerManager, this.gameHandler));
        this.registerEvents(new PlayerChatListener(this.gameHandler, this.playerManager));
        this.registerEvents(new PlayerHealListener(this.playerManager));
        this.registerEvents(new PlayerEditListener(this.playerManager));
        this.registerEvents(new PlayerFallOffListener(this.playerManager));

        final GameInventory gameInventory = new GameInventory(this, this.gameHandler, this.playerManager);
        this.registerEvents(new PlayerItemListener(this.playerManager, gameInventory));

        this.registerEvents(this.commandListener);
        this.registerEvents(new ListPingListener());
    }

    public void registerEvents(final Listener listener) {
        this.pluginManager.registerEvents(listener, this);
    }
}
