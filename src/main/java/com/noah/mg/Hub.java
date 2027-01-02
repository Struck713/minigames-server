package com.noah.mg;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.noah.mg.command.CommandManager;
import com.noah.mg.command.general.AnnounceCommand;
import com.noah.mg.command.general.EditCommand;
import com.noah.mg.command.general.GameModeCommand;
import com.noah.mg.command.general.HelpCommand;
import com.noah.mg.command.general.HeyCommand;
import com.noah.mg.command.general.ListCommand;
import com.noah.mg.command.general.MessageCommand;
import com.noah.mg.command.general.SendCommand;
import com.noah.mg.command.general.ServerCommand;
import com.noah.mg.command.general.StaffChatCommand;
import com.noah.mg.command.test.ParseCommand;
import com.noah.mg.command.test.TestCommand;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.cosmetics.CrateCommand;
import com.noah.mg.database.DataStore;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.DataStore;
import com.noah.mg.game.GameCommand;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.GameJoinCommand;
import com.noah.mg.game.GameLobbyCollection;
import com.noah.mg.game.GameManager;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.game.kit.OwnedKitManager;
import com.noah.mg.game.map.MapCommand;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.game.menu.GameInventory;
import com.noah.mg.hub.HubCommand;
import com.noah.mg.hub.entity.Bubba;
import com.noah.mg.hub.entity.ChangeLog;
import com.noah.mg.hub.entity.GameLeavePortal;
import com.noah.mg.hub.entity.GamePortal;
import com.noah.mg.hub.entity.Help;
import com.noah.mg.hub.entity.InteractableManager;
import com.noah.mg.hub.entity.Marty;
import com.noah.mg.hub.message.ListPingListener;
import com.noah.mg.hub.message.MessageManager;
import com.noah.mg.hub.parkour.Parkour;
import com.noah.mg.hub.parkour.ParkourCommand;
import com.noah.mg.hub.parkour.ParkourManager;
import com.noah.mg.hub.tendril.Tendril;
import com.noah.mg.hub.world.WorldCommand;
import com.noah.mg.hub.world.WorldManager;
import com.noah.mg.listeners.PlayerChatListener;
import com.noah.mg.listeners.PlayerEditListener;
import com.noah.mg.listeners.PlayerStateListener;
import com.noah.mg.menu.MenuListener;
import com.noah.mg.player.CoinCommand;
import com.noah.mg.player.CoinTransactions;
import com.noah.mg.player.PlayerLoginListener;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.ProfileCommand;
import com.noah.mg.player.RankCommand;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.friends.FriendCommand;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.log.LogCommand;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.player.punish.IssuePunishmentCommand;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.player.punish.RevokePunishmentCommand;
import com.noah.mg.player.punish.WarningCommand;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.scoreboard.ScoreboardUpdater;
import com.noah.mg.util.TrigUtil;
import com.noah.mg.util.world.EntityUtil;

public class Hub extends JavaPlugin {

    public static final Gson GSON = new GsonBuilder().create();

    private static final long AUTOSAVE_TICKS = 20L * 60 * 5;

    private PlayerManager playerManager;
    private PlayerTransport playerTransport;
    private CommandManager commandManager;
    private StatisticsManager statisticsManager;
    private FriendManager friendManager;
    private CosmeticManager cosmeticManager;
    private PunishmentManager punishmentManager;
    private OwnedKitManager ownedKitManager;

    private GameManager gameManager;

    private WorldManager worldManager;
    private LogManager logManager;
    private UUIDManager uuidManager;
    private MessageManager messageManager;

    private ParkourManager parkourManager;
    private InteractableManager interactableManager;
    private GameInventory gameInventory;

    private DataStore dataStore;
    private DatabaseExecutor database;

    @Override
    public void onEnable() {
        this.saveDefaultConfig();
        String url = this.getConfig().getString("database.url");
        try {
            this.dataStore = DataStore.open(url,
                    this.getConfig().getString("database.user"),
                    this.getConfig().getString("database.password"));
        } catch (SQLException | RuntimeException e) {
            this.getLogger().log(Level.SEVERE, "Could not open the database at " + url + ". Disabling the plugin.", e);
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // A callback that finds the plugin disabled is dropped: there is nothing left to update.
        this.database = new DatabaseExecutor(task -> {
            if (this.isEnabled()) Bukkit.getScheduler().runTask(this, task);
        }, this.getLogger());
        CoinTransactions transactions = new CoinTransactions(this.database, this.dataStore.players(),
                uuid -> this.playerManager.getByUUID(uuid));

        this.worldManager = new WorldManager();
        this.logManager = new LogManager(this, this.dataStore.logs(), this.database);
        this.messageManager = new MessageManager(this.dataStore.messages());

        this.playerManager = new PlayerManager(this.dataStore.players(),
                this.statisticsManager = new StatisticsManager(this.dataStore.statistics(), transactions, this.database),
                this.database);
        this.playerTransport = new PlayerTransport(this, this.playerManager, this.logManager);
        this.friendManager = new FriendManager(this.dataStore.friends(), this.playerManager, this.database);
        this.punishmentManager = new PunishmentManager(this.dataStore.punishments(), this.playerManager, this.database);
        this.uuidManager = new UUIDManager(this.dataStore.names(), this.playerManager, this.database);
        this.commandManager = new CommandManager(this, this.playerManager);
        this.cosmeticManager = new CosmeticManager(this.dataStore.cosmetics(), this.database);
        this.ownedKitManager = new OwnedKitManager(this.dataStore.kits(), transactions, this.database);

        this.gameManager = new GameManager(this, this.playerManager, this.playerTransport, this.statisticsManager);
        this.gameInventory = new GameInventory(this, this.gameManager, this.playerManager, this.playerTransport);

        new ScoreboardUpdater(this.playerManager).runTaskTimer(this, 0L, 20L);
        // Puts the experience bar back after something has reset the player.
        Bukkit.getScheduler().runTaskTimer(this, () -> this.playerManager.getPlayers().forEach(SlimePlayer::refreshExperienceBar), 0L, 100L);

        // So a crash loses minutes of progress, not everything since joining.
        Bukkit.getScheduler().runTaskTimer(this, this.playerManager::saveAll, AUTOSAVE_TICKS, AUTOSAVE_TICKS);

        World hub = Bukkit.getWorld(ServerConstants.HUB_WORLD);
        EntityUtil.clearAll(hub);

        Tendril tendril = new Tendril(new Location(hub, 129, 65, 0), new Location(hub, 134.5, 66, 0.5));
        tendril.runTaskTimer(this, 0L, 1L);
        this.registerEvents(tendril);

        this.registerInteractables();
        this.registerCommands();
        this.registerListeners();

        final PluginManager pluginManager = Bukkit.getPluginManager();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            pluginManager.callEvent(new PlayerJoinEvent(player, "RELOAD"));
            getLogger().info("Reloaded the profile of: " + player.getName());
        }

        getLogger().info("LOADED!");
    }

    @Override
    public void onDisable() {
        // Startup can stop part way (for example if the database is unreachable), so every step checks what exists.
        try {
            World hub = Bukkit.getWorld(ServerConstants.HUB_WORLD);
            if (hub != null) EntityUtil.clearAll(hub);

            Bukkit.getBossBars().forEachRemaining(BossBar::removeAll);

            if (this.playerManager != null) {
                // A copy, because saving removes from the manager.
                for (SlimePlayer player : this.playerManager.getPlayers().stream().filter(Objects::nonNull).toList()) {
                    // One player that cannot be saved must not stop everyone else.
                    try {
                        this.playerManager.saveAndRemove(player);
                    } catch (RuntimeException e) {
                        this.getLogger().log(Level.SEVERE, "Could not save player " + player.getUUID() + " on shutdown", e);
                    }
                }
            }

            if (this.parkourManager != null) this.parkourManager.clean();
            if (this.interactableManager != null) this.interactableManager.clean();
            if (this.gameManager != null) this.gameManager.clean();

            if (this.worldManager != null) this.worldManager.saveWorlds();
        } finally {
            // Always runs, so a failure above cannot lose queued writes or logs, or leak the connection pool.
            try {
                // Queued writes, then logs, which need the players those writes store.
                if (this.database != null) this.database.shutdown();
                if (this.logManager != null) this.logManager.shutdown();
            } finally {
                if (this.dataStore != null) this.dataStore.close();
            }
        }
    }

    public void registerCommands() {

        //admin
        this.commandManager.register(new EditCommand());
        this.commandManager.register(new GameCommand(this.gameManager));
        this.commandManager.register(new CoinCommand(this.playerManager));
        this.commandManager.register(new WorldCommand(this.worldManager));
        this.commandManager.register(new MapCommand());
        this.commandManager.register(new RankCommand(this.playerManager));
        this.commandManager.register(new LogCommand(this.logManager, this.uuidManager));
        this.commandManager.register(new ProfileCommand(this.uuidManager, this.playerManager, this.statisticsManager, this.ownedKitManager, this.friendManager, this.punishmentManager, this.cosmeticManager, this.database));
        this.commandManager.register(new GameModeCommand());
        this.commandManager.register(new StaffChatCommand(this.playerManager));
        this.commandManager.register(new AnnounceCommand());
        this.commandManager.register(new ServerCommand());
        this.commandManager.register(new SendCommand(this.playerManager, this.playerTransport));
        this.commandManager.register(new ListCommand());

        // punishment
        this.commandManager.register(new WarningCommand(this.uuidManager, this.playerManager, this.punishmentManager));
        this.commandManager.register(new IssuePunishmentCommand(Punishment.Type.MUTED, this.uuidManager, this.playerManager, this.punishmentManager));
        this.commandManager.register(new RevokePunishmentCommand(Punishment.Type.MUTED, this.uuidManager, this.playerManager, this.punishmentManager));
        this.commandManager.register(new IssuePunishmentCommand(Punishment.Type.BAN, this.uuidManager, this.playerManager, this.punishmentManager));
        this.commandManager.register(new RevokePunishmentCommand(Punishment.Type.BAN, this.uuidManager, this.playerManager, this.punishmentManager));

        //player
        this.commandManager.register(new HelpCommand(this.playerManager));
        this.commandManager.register(new HubCommand(this.playerTransport));
        this.commandManager.register(new HeyCommand());
        this.commandManager.register(new ParkourCommand(this.parkourManager));
        this.commandManager.register(new MessageCommand.Send(this.playerManager));
        this.commandManager.register(new MessageCommand.Reply(this.playerManager));
        this.commandManager.register(new CrateCommand(this.cosmeticManager));
        this.commandManager.register(new FriendCommand(this.playerManager, this.playerTransport, this.uuidManager, this.friendManager, this.statisticsManager, this.database));
        GameItems.all(gameItem -> this.commandManager.register(new GameJoinCommand(this.playerTransport, this.gameManager, gameItem)));

        //test
        if (this.getConfig().getBoolean("test-commands")) {
            this.commandManager.register(new TestCommand(this, this.playerManager, this.cosmeticManager));
            this.commandManager.register(new ParseCommand());
        }

    }

    public void registerListeners() {
        this.registerEvents(new PlayerLoginListener(this.playerManager, this.playerTransport, this.uuidManager, this.logManager, this.cosmeticManager, this.punishmentManager, this.statisticsManager, this.database));
        this.registerEvents(new PlayerChatListener(this.playerManager, this.logManager));
        this.registerEvents(new PlayerStateListener(this.playerManager, this.playerTransport, this.uuidManager, this.friendManager, this.statisticsManager, this.ownedKitManager, this.cosmeticManager, this.gameInventory, this.database));
        this.registerEvents(new PlayerEditListener(this.playerManager));

        this.registerEvents(this.commandManager);
        this.registerEvents(new ListPingListener(this.messageManager));

        this.registerEvents(new MenuListener());
    }

    public void registerInteractables() {

        this.parkourManager = new ParkourManager(this.dataStore.parkour(), this.database);
        this.parkourManager.add(
            new Parkour(this.parkourManager, "Castle",
                List.of(
                        new MapPoint(78.5, 78, 70.5, 95f, 0f),
                        new MapPoint(102.5, 74, 54.5, -90, 0),
                        new MapPoint(122.5, 72.5, 35.5, -130, 15),
                        new MapPoint(133.5, 78, 19.5, 0, 0)
                ),
                1000, 
                72
            )
        );

        this.interactableManager = new InteractableManager(this, this.playerManager);
        this.registerEvents(this.interactableManager);

        Location spawnLocation = ServerConstants.getSpawnLocation();
        World world = spawnLocation.getWorld();
        this.interactableManager.create(new Marty(world));
        this.interactableManager.create(new Bubba(this, this.statisticsManager, world));
        this.interactableManager.create(new ChangeLog(this.messageManager, world));
        this.interactableManager.create(new Help(world));

        Map<GameItems, GameLobbyCollection> lobbies = this.gameManager.getLobbies();
        List<Vector> circle = TrigUtil.unitCircle(lobbies.size());
        int scalar = 23;
        int index = 0;
        for (GameItems item : lobbies.keySet()) {
            double x = spawnLocation.getX() + circle.get(index).getX() * scalar;
            double z = spawnLocation.getZ() + circle.get(index).getZ() * scalar;
            this.interactableManager.create(new GamePortal(this, item, new Location(world, x, 65, z, 0f, 0f), this.gameManager, this.gameInventory));
            index++;
        }
        this.gameManager.startBoostRotator(this.interactableManager);

        World gameLobby = Bukkit.getWorld(ServerConstants.GAMELOBBY_WORLD);
        this.interactableManager.create(new GameLeavePortal(this, this.playerTransport, new Location(gameLobby, 11.5, 62, -1.5, 90f, 0f)));
    }

    public void registerEvents(final Listener listener) {
        final PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(listener, this);
    }
}
