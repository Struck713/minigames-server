package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapData;
import com.noah.smg.game.map.MapManager;
import com.noah.smg.game.payout.Payout;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameLobbyScoreboard;
import com.noah.smg.scoreboard.boards.LobbyScoreboard;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.player.PlayerUtil;
import com.noah.smg.util.player.SoundUtil;
import com.noah.smg.util.player.TitleUtil;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.UUID;
import java.util.logging.Logger;

public class GameLobby {

    public static ItemBuilder VOTING_ITEM = new ItemBuilder(Material.PAPER).name(ServerConstants.PRIMARY_COLOR + "Vote");
    public static ItemBuilder KIT_ITEM = new ItemBuilder(Material.CHEST_MINECART).name(ServerConstants.PRIMARY_COLOR + "Kits");

    private Hub hub;
    @Getter private int id;
    @Getter private Game game;
    @Getter private MapManager mapManager;
    private PlayerDataManager playerManager;
    private GameHandler gameHandler;
    private BukkitTask loop;
    private int lobbyTime;
    private int gameTime;
    private int preclock;
    private int endclock;

    private boolean mapVoting;
    private int votingTime;

    private boolean forced = false;

    public GameLobby(Hub hub, GameHandler gameHandler, PlayerDataManager playerManager, int id, Game game) {
        this.preclock = 10;
        this.endclock = 10;
        this.id = id;
        this.game = game;
        this.hub = hub;
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        Logger logger = hub.getLogger();

        this.mapManager = new MapManager(hub, gameHandler, playerManager, this);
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

        this.loop = new BukkitRunnable() {
            public void run() {
                GameState gameState = game.getGameState();
                if (game.getPlayers().size() < game.getMinPlayers()) {
                    if (lobbyTime != game.getLobbyTime()) {
                        lobbyTime = game.getLobbyTime();
                    }
                    updateScoreboardLine(13, ChatColor.WHITE + "Waiting for players...");
                    return;
                }
                if (gameState == GameState.LOBBY) {
                    updateScoreboardLine(13, ChatColor.WHITE + "Game starting in " + ServerConstants.PRIMARY_COLOR + (lobbyTime - 1) + "s");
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

                        Map current = game.getSelectedMap();
                        MapData mapData = current.getData();
                        broadcast(ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + "-----------------------------");
                        broadcast(" ");
                        broadcast(ChatColor.WHITE + mapData.getName() + ChatColor.GRAY + " by " + ChatColor.WHITE + mapData.authors());
                        broadcast(ChatColor.WHITE + mapData.getDescription());
                        broadcast(" ");
                        broadcast(ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + "-----------------------------");
                        broadcast("Freeze", "You cannot move.");
                        game.setGameState(GameState.PRESTARTED);
                        game.start();
                    }
                }
                if (gameState == GameState.PRESTARTED) {
                    preclock--;
                    actionbar(ChatColor.GRAY + "You will unfreeze in " + ChatColor.WHITE + preclock + ChatColor.GRAY + " seconds");
                    if (preclock <= 0) {
                        broadcast("Freeze", "You may now move.");
                        game.preUpdate();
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
                        for (PlayerData player : game.getPlayers()) {
                            PlayerData winner = null;
                            if (game.getWinner() == null) {
                                if (game.getAlive().size() != 0) {
                                    winner = game.getAlive().get(0);
                                }
                            } else {
                                winner = getConnectedPlayer(game.getWinner());
                            }
                            Player bukkitPlayer = player.toBukkit();
                            bukkitPlayer.setGameMode(GameMode.SPECTATOR);
                            TitleUtil.sendTitle(bukkitPlayer, ChatColor.GREEN + "Game Over", ChatColor.GRAY + ((winner != null) ? (ChatColor.WHITE + winner.toBukkit().getName() + ChatColor.GRAY + " won") : "No winner"), 1, 3, 1);
                        }
                    }
                    endclock--;
                    if (endclock <= 0) {
                        game.setGameState(GameState.STOPPED);
                    }
                }
                if (gameState == GameState.STOPPED) {
                    game.stop();

                    game.setAlive(new ArrayList<>());
                    game.setDead(new ArrayList<>());

                    lobbyTime = game.getLobbyTime();
                    gameTime = game.getGameTime();
                    votingTime = game.getLobbyTime() - 10;
                    mapVoting = false;
                    forced = false;
                    preclock = 10;
                    endclock = 10;

                    for (PlayerData player : game.getPlayers()) {
                        Player bukkitPlayer = player.toBukkit();
                        bukkitPlayer.setGameMode(GameMode.SURVIVAL);

                        PlayerUtil.clear(bukkitPlayer);
                        PlayerInventory inventory = bukkitPlayer.getInventory();
                        inventory.setItem(0, GameLobby.VOTING_ITEM.build());
                        inventory.setItem(1, GameLobby.KIT_ITEM.build());

                        player.setFlag(PlayerData.Flags.FEED, PlayerData.Flags.FEED.getDefault());
                        player.setFlag(PlayerData.Flags.HEAL, PlayerData.Flags.HEAL.getDefault());

                        bukkitPlayer.teleport(ServerConstants.getGameLobbyLocation());

                        Payout payout = game.getPayout(player);
                        payout.payout();

                        ScoreboardWrapper scoreboard = new GameLobbyScoreboard(game.getName(), id);
                        player.setScoreboardWrapper(scoreboard);
                        scoreboard.load(bukkitPlayer);

                    }
                    game.setGameState(GameState.LOBBY);

                    Map map = game.getSelectedMap();
                    map.unload();

                    mapManager.reset();

                }
            }
        }.runTaskTimer(this.hub, 20L, 20L);
    }

    public void join(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();

        if (game.getGameState() != GameState.LOBBY) {
            bukkitPlayer.setGameMode(GameMode.SPECTATOR);
            bukkitPlayer.getInventory().clear();
            this.broadcast("");
        }

        game.getPlayers().add(player);
        String name = player.getDisplayName();
        this.broadcast(ChatColor.WHITE + name + ChatColor.GRAY + " joined the lobby.");

        GameLobbyScoreboard scoreboard = new GameLobbyScoreboard(game.getName(), id);
        player.setScoreboardWrapper(scoreboard);
        scoreboard.load(bukkitPlayer);

        if (this.game.hasKitManager()) {
            KitManager kitManager = this.game.getKitManager();
            kitManager.select(player, kitManager.getDefaultKit());
        }

        player.setFlag(PlayerData.Flags.GAME, true);

        Location lobby = ServerConstants.getGameLobbyLocation();
        bukkitPlayer.teleport(lobby);

        PlayerUtil.clear(bukkitPlayer);
        PlayerInventory inventory = bukkitPlayer.getInventory();
        if (this.game.getGameState() != GameState.STARTED) {
            inventory.setItem(0, GameLobby.VOTING_ITEM.build());
            inventory.setItem(1, GameLobby.KIT_ITEM.build());
        }
    }

    public void leave(PlayerData player) {
        this.game.getPlayers().remove(player);
        if (this.game.hasKitManager()) this.game.getKitManager().clear(player); //clear active kit

        String name = player.getDisplayName();
        this.broadcast(ChatColor.WHITE + name + ChatColor.GRAY + " left the lobby.");

        ScoreboardWrapper wrapper = new LobbyScoreboard();
        player.setScoreboardWrapper(wrapper);

        Player bukkitPlayer = player.toBukkit();
        wrapper.load(bukkitPlayer);

        player.setFlag(PlayerData.Flags.GAME, false);
        player.setFlag(PlayerData.Flags.FEED, true);
        player.setFlag(PlayerData.Flags.HEAL, true);

        Location hub = ServerConstants.getSpawnLocation();
        bukkitPlayer.teleport(hub);
        PlayerUtil.clear(bukkitPlayer);
        PlayerUtil.giveJoinItems(bukkitPlayer);
    }

    public boolean force(int time) {
        if (forced) {
            return true;
        }
        this.forced = true;
        this.lobbyTime = time;

        //force map voting
        forceMap(mapManager.highestVoted());
        return false;
    }

    public void forceMap(Map map) {
        MapData mapData = map.getData();
        String mapName = mapData.getName();
        game.setSelectedMap(map);

        broadcast("Selected the map: " + ChatColor.WHITE + mapName + ChatColor.GRAY + " by " + ChatColor.WHITE + mapData.authors());
        updateScoreboardLine(8, ChatColor.WHITE + "Map: " + ServerConstants.PRIMARY_COLOR + mapName);

        mapVoting = true;
        map.load(this);
    }

    public void setupPlayers() {

        ScoreboardWrapper gameScoreboard = this.getGame().getGameScoreboard();

        this.game.getAlive().addAll(this.game.getPlayers());
        for (PlayerData playerData : this.game.getAlive()) {

            playerData.setFlag(PlayerData.Flags.FEED, false);
            playerData.setFlag(PlayerData.Flags.HEAL, false);

            Player player = playerData.toBukkit();
            player.setGameMode(GameMode.ADVENTURE);
            player.setHealth(20.0);
            player.setFoodLevel(20);
            player.getInventory().clear();

            playerData.setScoreboardWrapper(gameScoreboard);
            gameScoreboard.load(player);

        }
    }

    public PlayerData getConnectedPlayer(UUID uuid) {
        for (PlayerData player : getGame().getPlayers()) {
            if (player.getUUID().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public PlayerData getConnectedPlayer(Player player) {
        return getConnectedPlayer(player.getUniqueId());
    }

    public void broadcast(String message) {
        broadcast(game.getName(), message);
    }

    public void broadcast(String module, String message) {
        for (PlayerData player : this.game.getPlayers()) {
            Player bukkitPlayer = player.toBukkit();
            bukkitPlayer.sendMessage(Lang.get(module, message));
        }
    }


    public void broadcastSound(Sound sound, float pitch) {
        SoundUtil.sendAll(this.game.getPlayers(), sound, pitch, 1.0f);
    }

    public void actionbar(String message) {
        for (PlayerData player : this.game.getPlayers()) {
            TitleUtil.sendActionBar(player.toBukkit(), message);
        }
    }

    public void updateScoreboardLine(int line, String newLine) {
        for (PlayerData player : this.game.getPlayers()) {
            ScoreboardWrapper wrapper = player.getScoreboardWrapper();
            wrapper.setLine(line, newLine);
        }
    }

    public boolean isFull() {
        return this.game.getPlayers().size() >= this.game.getMaxPlayers();
    }

    public String getName() {
        return this.getGame().getName() + " #" + this.getId();
    }

}
