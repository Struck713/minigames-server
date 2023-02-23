package com.noah.mg.game;

import com.noah.mg.Hub;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapInformation;
import com.noah.mg.game.map.MapStore;
import com.noah.mg.hub.entity.InteractableManager;
import com.noah.mg.hub.entity.portal.GamePortal;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

public class GameManager {

    private Logger logger = Logger.getLogger("GameManager");
    private Hub plugin;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    private java.util.Map<GameItems, GameLobbyCollection> lobbies;
    private BukkitTask boosterRotator;

    public GameManager(Hub plugin, PlayerManager playerManager, StatisticsManager statisticsManager) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
        this.lobbies = new HashMap<>();
        new PlayerGameListener(this.plugin, this.playerManager, this, this.statisticsManager);

        // create them all!
        GameItems.all(item -> this.lobbies.put(item, new GameLobbyCollection(item)));

        for (int i = 0; i < 2; i++) this.create(GameItems.TNTTAG);
        //for (int i = 0; i < 2; i++) this.create(GameItems.BOAT_RACE);
        for (int i = 0; i < 2; i++) this.create(GameItems.DOGFIGHT);
        for (int i = 0; i < 2; i++) this.create(GameItems.ICE_BALL);

        this.create(GameItems.ZOMBIE_SURVIVAL);
        this.create(GameItems.MURDER_MYSTERY);
        this.create(GameItems.MICRO_ARCADE);

        this.logger.info("Setup " + this.lobbies.size() + " game collections.");
    }

    public GameLobby create(GameItems item) {
        GameLobbyCollection collection = this.findAll(item);
        Game game = item.newInstance();
        if (game == null) return null;

        int id = collection.size();
        GameLobby newLobby = new GameLobby(this.plugin, this, this.playerManager, this.statisticsManager, game, id, collection.getMapStore());
        newLobby.loop();

        game.setPlugin(this.plugin);
        game.setPlayerManager(this.playerManager);
        game.setGameManager(this);
        game.setLobby(newLobby);
        game.setGameItem(item);

        collection.add(newLobby);
        this.lobbies.put(item, collection);
        this.logger.info("Added lobby #" + newLobby.getId() + " for game " + game.getName() + ".");
        return newLobby;
    }

    public void join(PlayerData player, GameItems gameItem) {
        GameLobbyCollection lobbies = this.findAll(gameItem);
        GameLobby lobby = lobbies.stream()
                .filter(needle -> !needle.isFull())
                .findFirst()
                .orElse(null);

        if (lobby == null) {
            player.sendMessage(Lang.get("Game", ChatColor.RED + "There are no available lobbies for this game!"));
            return;
        }

        this.playerManager.transport(player, lobby);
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
        this.lobbies.values().stream()
                .flatMap(GameLobbyCollection::stream)
                .map(GameLobby::getGame)
                .map(Game::getMap)
                .filter(Objects::nonNull)
                .forEach(Map::unload);
    }

    public java.util.Map<GameItems, GameLobbyCollection> getLobbies() {
        return this.lobbies;
    }

}
