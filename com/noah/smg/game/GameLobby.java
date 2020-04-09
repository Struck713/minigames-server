package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapManager;
import com.noah.smg.game.payout.Payout;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.logging.Logger;

public class GameLobby {
    public static final ItemBuilder VOTING_ITEM;

    static {
        VOTING_ITEM = new ItemBuilder(Material.PAPER).name(ChatColor.YELLOW + "Vote");
    }

    private Hub hub;
    private int id;
    private Game game;
    private MapManager mapManager;
    private BukkitTask loop;
    private int lobbyTime;
    private int gameTime;
    private int preclock;
    private int endclock;
    private boolean mapVoting;
    private int votingTime;

    public GameLobby(final Hub hub, final int id, final Game game) {
        this.preclock = 10;
        this.endclock = 10;
        this.id = id;
        this.game = game;
        this.hub = hub;
        final Logger logger = hub.getLogger();
        this.mapManager = new MapManager(this);
        for (final Map map : this.mapManager.getMaps()) {
            final String tag = "[" + game.getName() + " #" + id + "] ";
            logger.info(tag + "Loaded the map: " + map.getName());
            logger.info(tag + "|: " + map.getDescription());
            logger.info(tag + "|: " + map.getAuthors());
            logger.info(tag + "|: " + map.getPoints().size());
        }
    }

    public void loop() {
        this.game.load();
        this.game.setPlayers(new ArrayList<>());
        this.game.setAlive(new ArrayList<>());
        this.game.setDead(new ArrayList<>());
        this.game.setGameState(GameState.LOBBY);
        this.lobbyTime = this.game.getLobbyTime();
        this.gameTime = this.game.getGameTime();
        this.votingTime = this.game.getLobbyTime() - 10;
        final GameLobby thisLobby = this;
        this.loop = new BukkitRunnable() {
            public void run() {
                final GameState gameState = game.getGameState();
                if (game.getPlayers().size() < game.getMinPlayers()) {
                    if (lobbyTime != game.getLobbyTime()) {
                        lobbyTime = game.getLobbyTime();
                    }
                    updateScoreboardLine(13, ChatColor.GRAY + "Waiting for players...");
                    return;
                }
                if (gameState == GameState.LOBBY) {
                    updateScoreboardLine(13, ChatColor.WHITE + "Game starting in " + ChatColor.YELLOW + (lobbyTime - 1) + "s");
                    lobbyTime--;
                    votingTime--;
                    if (votingTime <= 0 && !mapVoting) {
                        forceMap(mapManager.highestVoted());
                    }
                    if (lobbyTime % 15 == 0) {
                        broadcastSound(Sound.BLOCK_TRIPWIRE_CLICK_ON, 1.0f);
                    }
                    if (lobbyTime <= 10) {
                        broadcastSound(Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f);
                    }
                    if (lobbyTime <= 0) {
                        setupPlayers();
                        final Map current = game.getSelectedMap();
                        broadcast(ChatColor.WHITE + current.getName() + ChatColor.GRAY + " by " + ChatColor.WHITE + current.authors());
                        broadcast(ChatColor.WHITE + current.getDescription());
                        broadcast(Lang.get("Freeze", "You cannot move."));
                        game.setGameState(GameState.PRESTARTED);
                        game.start();
                    }
                }
                if (gameState == GameState.PRESTARTED) {
                    preclock--;
                    actionbar(ChatColor.WHITE.toString() + ChatColor.BOLD + "You will unfreeze in " + preclock + " seconds");
                    if (preclock <= 0) {
                        broadcast(Lang.get("Freeze", "You may now move."));
                        game.setGameState(GameState.STARTED);
                    }
                }
                if (gameState == GameState.STARTED) {
                    gameTime--;
                    game.update();
                    if (gameTime <= 0) {
                        game.setGameState(GameState.ENDED);
                    }
                }
                if (gameState == GameState.ENDED) {
                    if (endclock == 10) {
                        for (final ConnectedPlayer player : game.getPlayers()) {
                            ConnectedPlayer winner = null;
                            if (game.getAlive().size() != 0) {
                                winner = game.getAlive().get(0);
                            }
                            final Player bukkitPlayer = player.getPlayer();
                            bukkitPlayer.setGameMode(GameMode.SPECTATOR);
                            TitleUtil.sendTitle(bukkitPlayer, ChatColor.GREEN + "Game Over", ChatColor.GRAY + ((winner != null) ? (ChatColor.WHITE + winner.getPlayer().getName() + ChatColor.GRAY + " won") : "No winner"), 1, 3, 1);
                        }
                    }
                    endclock--;
                    if (endclock <= 0) {
                        game.setGameState(GameState.STOPPED);
                    }
                }
                if (gameState == GameState.STOPPED) {
                    game.stop();
                    game.setAlive(new ArrayList<ConnectedPlayer>());
                    game.setDead(new ArrayList<ConnectedPlayer>());
                    lobbyTime = game.getLobbyTime();
                    gameTime = game.getGameTime();
                    votingTime = game.getLobbyTime() - 10;
                    mapVoting = false;
                    preclock = 10;
                    endclock = 10;
                    for (final ConnectedPlayer player : game.getPlayers()) {
                        final Player bukkitPlayer2 = player.getPlayer();
                        bukkitPlayer2.setGameMode(GameMode.SURVIVAL);
                        final PlayerInventory inventory = bukkitPlayer2.getInventory();
                        inventory.clear();
                        inventory.setItem(0, GameLobby.VOTING_ITEM.build());
                        bukkitPlayer2.teleport(ServerConstants.getGameLobbyLocation());
                        final Payout payout = game.getPayout(player);
                        payout.payout();
                    }
                    game.setGameState(GameState.LOBBY);
                }
            }
        }.runTaskTimer((Plugin) this.hub, 20L, 20L);
    }

    public void join(final ConnectedPlayer player) {
        this.game.getPlayers().add(player);
        final String name = player.getPlayer().getName();
        this.broadcast(ChatColor.YELLOW + name + ChatColor.GRAY + " joined the lobby.");
        final ScoreboardWrapper wrapper = new ScoreboardWrapper("gamelobby");
        player.setScoreboardWrapper(wrapper);
        wrapper.setTitle(ChatColor.YELLOW + ChatColor.BOLD.toString() + this.game.getName() + ChatColor.RESET + " - " + ChatColor.YELLOW + ChatColor.BOLD.toString() + "#" + this.id);
        wrapper.initGameLobby();
        final Player bukkitPlayer = player.getPlayer();
        wrapper.load(bukkitPlayer);
        player.setGame(true);
        final Location lobby = ServerConstants.getGameLobbyLocation();
        bukkitPlayer.teleport(lobby);
        final PlayerInventory inventory = bukkitPlayer.getInventory();
        inventory.clear();
        if (this.game.getGameState() != GameState.STARTED) {
            inventory.setItem(0, GameLobby.VOTING_ITEM.build());
        }
    }

    public void leave(final ConnectedPlayer player) {
        this.game.getPlayers().remove(player);
        final String name = player.getPlayer().getName();
        this.broadcast(ChatColor.YELLOW + name + ChatColor.GRAY + " left the lobby.");
        final ScoreboardWrapper wrapper = new ScoreboardWrapper("lobby");
        player.setScoreboardWrapper(wrapper);
        wrapper.setTitle(ChatColor.YELLOW + ChatColor.BOLD.toString() + "Struck's Minigames");
        wrapper.initLobby();
        final Player bukkitPlayer = player.getPlayer();
        wrapper.load(bukkitPlayer);
        player.setGame(false);
        final Location hub = ServerConstants.getSpawnLocation();
        bukkitPlayer.teleport(hub);
        PlayerUtil.giveJoinItems(bukkitPlayer);
    }

    public void force(int time) {
        this.lobbyTime = time;

        //force map voting
        forceMap(mapManager.highestVoted());
    }

    public void forceMap(Map map) {
        final String mapName = map.getName();
        game.setSelectedMap(map);

        broadcast("Selected the map: " + ChatColor.WHITE + mapName + ChatColor.GRAY + " by " + ChatColor.WHITE + map.authors());
        updateScoreboardLine(8, ChatColor.WHITE + "Map: " + ChatColor.YELLOW + mapName);

        mapVoting = true;
        map.load(this);
    }

    public void setupPlayers() {
        this.game.getAlive().addAll(this.game.getPlayers());
        for (final ConnectedPlayer connectedPlayer : this.game.getAlive()) {
            final Player player = connectedPlayer.getPlayer();
            player.setGameMode(GameMode.ADVENTURE);
            player.setHealth(20.0);
            player.setFoodLevel(20);
            player.getInventory().clear();
        }
    }

    public void broadcast(final String message) {
        for (final ConnectedPlayer player : this.game.getPlayers()) {
            final Player bukkitPlayer = player.getPlayer();
            bukkitPlayer.sendMessage(Lang.get(this.game.getName(), message));
        }
    }

    public void broadcastSound(final Sound sound, final float pitch) {
        SoundUtil.sendAll(this.game.getPlayers(), sound, pitch, 1.0f);
    }

    public void actionbar(final String message) {
        for (final ConnectedPlayer player : this.game.getPlayers()) {
            TitleUtil.sendActionBar(player.getPlayer(), message);
        }
    }

    public void updateScoreboardLine(final int line, final String newLine) {
        for (final ConnectedPlayer player : this.game.getPlayers()) {
            final ScoreboardWrapper wrapper = player.getScoreboardWrapper();
            wrapper.setLine(line, newLine);
        }
    }

    public boolean isFull() {
        return this.game.getPlayers().size() >= this.game.getMaxPlayers();
    }

    public int getID() {
        return this.id;
    }

    public Game getGame() {
        return this.game;
    }

    public MapManager getMapManager() {
        return this.mapManager;
    }
}
