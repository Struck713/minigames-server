package com.noah.mg.game;

import com.noah.mg.Hub;
import com.noah.mg.hub.entity.GamePortal;
import com.noah.mg.hub.entity.InteractableManager;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class GameManager {

    private static final int MAP_COPY_SHUTDOWN_SECONDS = 30;

    private Logger logger = Logger.getLogger("GameManager");
    private final ExecutorService mapCopyExecutor = Executors.newSingleThreadExecutor(task -> new Thread(task, "map-copy"));
    private Hub plugin;
    private PlayerManager playerManager;
    private PlayerTransport playerTransport;
    private StatisticsManager statisticsManager;
    private java.util.Map<GameItems, GameLobbyCollection> lobbies;
    private BukkitTask boosterRotator;

    public GameManager(Hub plugin, PlayerManager playerManager, PlayerTransport playerTransport, StatisticsManager statisticsManager) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.playerTransport = playerTransport;
        this.statisticsManager = statisticsManager;
        this.lobbies = new HashMap<>();
        this.plugin.registerEvents(new PlayerGameListener(this.playerManager));

        // create them all!
        GameItems.all(item -> this.lobbies.put(item, new GameLobbyCollection(item)));

        for (int i = 0; i < 2; i++) this.create(GameItems.TNTTAG);
        for (int i = 0; i < 2; i++) this.create(GameItems.ICE_BALL);

        this.create(GameItems.ZOMBIE_SURVIVAL);
        this.create(GameItems.MURDER_MYSTERY);
        this.create(GameItems.HUNGER_GAMES);
        this.create(GameItems.BLOCK_HUNT);

        this.logger.info("Setup " + this.lobbies.size() + " game collections.");
    }

    public GameLobby create(GameItems item) {
        GameLobbyCollection collection = this.findAll(item);
        Game game = item.newInstance();
        if (game == null) return null;

        int id = collection.size();
        GameLobby newLobby = new GameLobby(this.plugin, this, this.playerManager, this.statisticsManager, game, id, collection.getMapStore());
        game.setPlugin(this.plugin);
        game.setPlayerManager(this.playerManager);
        game.setGameManager(this);
        game.setLobby(newLobby);
        game.setGameItem(item);

        newLobby.loop();

        collection.add(newLobby);
        this.lobbies.put(item, collection);
        this.logger.info("Added lobby #" + newLobby.getId() + " for game " + game.getName() + ".");
        return newLobby;
    }

    public void join(SlimePlayer player, GameItems gameItem) {
        GameLobbyCollection lobbies = this.findAll(gameItem);
        GameLobby lobby = lobbies.stream()
                .filter(needle -> !needle.isFull())
                .findFirst()
                .orElse(null);

        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "There are no available lobbies for this game!"));
            return;
        }

        this.playerTransport.sendToLobby(player, lobby);
    }

    public GameLobby find(GameItems gameItem, int id) {
        List<GameLobby> lobbies = this.findAll(gameItem);
        return lobbies.stream()
                .filter(lobby -> lobby.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public GameLobbyCollection findAll(GameItems gameItem) {
        GameLobbyCollection collection = this.lobbies.get(gameItem);
        if (collection == null) collection = new GameLobbyCollection(gameItem);
        return collection;
    }

    public void startBoostRotator(InteractableManager interactableManager) {
        if (this.boosterRotator != null) this.boosterRotator.cancel();
        this.boosterRotator = new BukkitRunnable() {
            @Override
            public void run() {
                lobbies.values().forEach(collection -> collection.setBoosted(false));
                GameItems item = RandomUtil.random(GameItems.values());
                if (!lobbies.containsKey(item)) return;

                GameLobbyCollection collection = lobbies.get(item);
                collection.setBoosted(true);
                lobbies.put(item, collection);

                interactableManager.ofClass(GamePortal.class).forEach(gamePortal -> gamePortal.showDoubleCoins(item));
            }
        }.runTaskTimer(this.plugin, 0l, 20 * 60 * 60); // rotate every hour
    }

    public boolean isBoosted(GameItems gameItem) {
        if (!this.lobbies.containsKey(gameItem)) return false;
        return this.lobbies.get(gameItem).isBoosted();
    }

    public void clean() {
        // resetting drops any copy still running and unloads the lobby's map
        this.lobbies.values().stream()
                .flatMap(GameLobbyCollection::stream)
                .forEach(GameLobby::reset);

        this.mapCopyExecutor.shutdown();
        try {
            if (!this.mapCopyExecutor.awaitTermination(MAP_COPY_SHUTDOWN_SECONDS, TimeUnit.SECONDS)) {
                this.logger.warning("A map was still being copied after " + MAP_COPY_SHUTDOWN_SECONDS + " seconds.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Runs map copies one at a time, so two can never write to the same folder. */
    Executor getMapCopyExecutor() {
        return this.mapCopyExecutor;
    }

    public java.util.Map<GameItems, GameLobbyCollection> getLobbies() {
        return this.lobbies;
    }

}
