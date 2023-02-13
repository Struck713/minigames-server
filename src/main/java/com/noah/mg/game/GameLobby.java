package com.noah.mg.game;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapData;
import com.noah.mg.game.map.MapManager;
import com.noah.mg.game.objects.Fireworks;
import com.noah.mg.game.payout.Payout;
import com.noah.mg.listeners.events.PlayerDataEvent;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameLobbyScoreboard;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import com.noah.mg.util.Events;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.player.PlayerUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.UUID;

public class GameLobby {

    private static ItemStack VOTING_ITEM = new ItemBuilder(Material.PAPER).name(ServerConstants.PRIMARY_COLOR + "Vote").build();
    private static ItemStack KIT_ITEM = new ItemBuilder(Material.CHEST_MINECART).name(ServerConstants.PRIMARY_COLOR + "Kits").build();
    //private static ItemStack INFO_ITEM = new ItemBuilder(Material.BOOK).name(ServerConstants.PRIMARY_COLOR + "How To Play").build();

    private Hub plugin;
    @Getter private int id;
    @Getter private Game game;
    @Getter private MapManager mapManager;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    private GameManager gameManager;

    private BukkitTask loop;

    private int lobbyTime;
    private int gameTime;
    private int pregameTime;
    private int endTime;

    private boolean mapVoting;
    private int votingTime;

    private boolean forced = false;

    public GameLobby(Hub plugin, GameManager gameManager, PlayerManager playerManager, StatisticsManager statisticsManager, int id, Game game) {
        this.endTime = 10;
        this.id = id;
        this.game = game;
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
    }

    public void loop() {
        this.game.load();
        this.mapManager = new MapManager(this.plugin, this.gameManager, this.playerManager, this);

        this.game.setPlayers(new ArrayList<>());
        this.game.setAlive(new ArrayList<>());
        this.game.setDead(new ArrayList<>());

        this.game.setState(Game.State.LOBBY);

        this.lobbyTime = this.game.getLobbyTime();
        this.gameTime = this.game.getGameTime();
        this.pregameTime = this.game.getPregameTime();
        this.votingTime = this.game.getLobbyTime() - 10;

        this.loop = new BukkitRunnable() {
            public void run() {
                Game.State state = game.getState();
                if (state == Game.State.LOBBY) {
                    if (isEmpty()) {
                        if (lobbyTime != game.getLobbyTime()) reset();
                        updateScoreboardLine(14, ChatColor.WHITE + "Waiting for players...");
                        return;
                    }

                    if (mapManager.hasNoMaps()) {
                        actionbar(ChatColor.RED.toString() + ChatColor.BOLD + "ERROR: " + ChatColor.RESET + "No maps found. Please contact an administrator.");
                        updateScoreboardLine(14, ChatColor.WHITE + "Game will not start.");
                        return;
                    }

                    updateScoreboardLine(14, ChatColor.WHITE + "Game starting in " + ServerConstants.PRIMARY_COLOR + (--lobbyTime) + "s");
                    votingTime--;
                    if (votingTime <= 0 && !mapVoting) forceMap(mapManager.highestVoted());
                    if (lobbyTime % 15 == 0) broadcastSound(Sound.BLOCK_TRIPWIRE_CLICK_ON, 1.0f);
                    if (lobbyTime <= 10) broadcastSound(Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f);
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
                        broadcastFormatted("You cannot move.");

                        game.setState(Game.State.PRE_STARTED);
                        game.start();
                        game.setCompetitive(game.getAlive().size() > 1); // if there is more than 1 player, competitive mode!
                    }
                }

                if (state == Game.State.PRE_STARTED) {
                    pregameTime--;
                    actionbar(ChatColor.GRAY + "You will unfreeze in " + ChatColor.WHITE + pregameTime + ChatColor.GRAY + " seconds");
                    if (pregameTime <= 0) {
                        broadcastFormatted("You can now move.");
                        game.preUpdate();
                        game.setState(Game.State.STARTED);
                    }
                }

                if (state == Game.State.STARTED) {
                    if (isEmpty() || gameTime <= 0) game.setState(Game.State.ENDED);
                    if (!game.isUnending()) gameTime--;
                    game.update();
                }

                if (state == Game.State.ENDED) {
                    if (endTime == 10) {
                        PlayerData winner = game.getWinner();
                        if (winner == null) {
                            if (!game.getAlive().isEmpty()) winner = game.getAlive().get(0);
                            game.setWinner(winner);
                        }

                        for (PlayerData player : game.getPlayers()) {
                            Player bukkitPlayer = player.toBukkit();
                            bukkitPlayer.setGameMode(GameMode.SPECTATOR);
                            TitleUtil.sendTitle(bukkitPlayer, ChatColor.GREEN + "Game Over", ChatColor.GRAY + ((winner != null) ? (ChatColor.WHITE + winner.toBukkit().getName() + ChatColor.GRAY + " won") : "No winner"), 1, 3, 1);
                        }
                    }
                    endTime--;
                    if (endTime <= 0) game.setState(Game.State.STOPPED);
                }

                if (state == Game.State.STOPPED) {
                    game.stop();

                    game.setAlive(new ArrayList<>());
                    game.setDead(new ArrayList<>());

                    lobbyTime = game.getLobbyTime();
                    pregameTime = game.getPregameTime();
                    gameTime = game.getGameTime();
                    votingTime = game.getLobbyTime() - 10;

                    mapVoting = false;
                    forced = false;
                    endTime = 10;

                    Location gameLobby = ServerConstants.getGameLobbyLocation();
                    for (PlayerData player : game.getPlayers()) {
                        Player bukkitPlayer = player.toBukkit();

                        PlayerUtil.reset(bukkitPlayer);
                        PlayerUtil.giveJoinItems(bukkitPlayer);

                        PlayerInventory inventory = bukkitPlayer.getInventory();
                        inventory.setItem(0, GameLobby.VOTING_ITEM);
                        inventory.setItem(1, GameLobby.KIT_ITEM);
                        inventory.setItem(7, ItemUtil.createBook(ServerConstants.PRIMARY_COLOR + "How To Play", game.getName()));

                        player.setFlag(PlayerData.Flags.FEED, PlayerData.Flags.FEED.getDefault());
                        player.setFlag(PlayerData.Flags.HEAL, PlayerData.Flags.HEAL.getDefault());

                        bukkitPlayer.teleport(gameLobby);

                        statisticsManager.addGameStatistic(player, game.getName(), game.isWinner(player));
                        Payout payout = game.getPayout(player);
                        payout.payout(game.isCompetitive());

                        player.getScoreboardWrapper().setType(new GameLobbyScoreboard(game, id));
                    }

                    game.setState(Game.State.LOBBY);
                    game.setWinner(null);
                    new Fireworks().runTaskTimer(plugin, 0l, 20l);

                    Map map = game.getSelectedMap();
                    map.unload();
                    mapManager.reset();
                }
            }
        }.runTaskTimer(this.plugin, 20L, 20L);
    }

    public void join(PlayerData player) {
        player.setGame(this.getGame());

        Player bukkitPlayer = player.toBukkit();
        player.setScoreboard(new GameLobbyScoreboard(game, id));

        PlayerUtil.reset(bukkitPlayer);
        PlayerUtil.giveJoinItems(bukkitPlayer);
        player.setDefaultFlag(PlayerData.Flags.FEED, PlayerData.Flags.HEAL);

        game.getPlayers().add(player);

        if (this.game.getState() != Game.State.LOBBY) {
            bukkitPlayer.setGameMode(GameMode.SPECTATOR);
            bukkitPlayer.teleport(game.getPlayers().get(0).toBukkit().getLocation());
            this.game.getDead().add(player);

            player.setScoreboard(game.getGameScoreboard());

            return;
        }

        bukkitPlayer.setGameMode(GameMode.SURVIVAL);
        bukkitPlayer.teleport(ServerConstants.getGameLobbyLocation());

        PlayerInventory inventory = bukkitPlayer.getInventory();
        inventory.setItem(0, GameLobby.VOTING_ITEM);
        inventory.setItem(1, GameLobby.KIT_ITEM);
        inventory.setItem(7, ItemUtil.createBook(ServerConstants.PRIMARY_COLOR + "How To Play", game.getName()));

        if (this.game.hasKitManager()) {
            KitManager kitManager = this.game.getKitManager();
            kitManager.select(player, kitManager.getDefaultKit());
        }

        this.broadcastFormatted("%s joined the lobby.", player.getDisplayName());
        Events.call(new PlayerDataEvent(player, PlayerDataEvent.Status.JOIN_GAME));
    }

    public void leave(PlayerData player) {
        this.game.getDead().remove(player);
        this.game.getAlive().remove(player);
        this.game.getPlayers().remove(player);

        if (this.game.hasKitManager()) this.game.getKitManager().clear(player); //clear active kit
        this.broadcastFormatted("%s left the lobby.", player.getDisplayName());

        player.setGame(null);
        player.setDefaultFlag(PlayerData.Flags.FEED, PlayerData.Flags.HEAL);

        Events.call(new PlayerDataEvent(player, PlayerDataEvent.Status.QUIT_GAME));
    }

    public void reset() {
        this.lobbyTime = this.game.getLobbyTime();
        this.gameTime = this.game.getGameTime();
        this.pregameTime = this.game.getPregameTime();
        this.votingTime = this.game.getLobbyTime() - 10;
        this.mapVoting = false;
        this.forced = false;
    }

    public boolean force(int time) {
        if (forced) return true;
        this.forced = true;
        this.lobbyTime = time;

        //force map voting
        forceMap(mapManager.highestVoted());
        return false;
    }

    public void forceMap(Map map) {
        if (mapVoting) return;

        MapData mapData = map.getData();
        String mapName = mapData.getName();
        this.game.setSelectedMap(map);

        broadcastFormatted("Selected the map: %s by %s", mapName, mapData.authors());
        updateScoreboardLine(9, ChatColor.WHITE + "Map: " + ServerConstants.PRIMARY_COLOR + mapName);

        this.mapVoting = true;
        this.votingTime = 0;
        map.load(this);
    }

    public void setupPlayers() {
        GameScoreboard gameScoreboard = this.getGame().getGameScoreboard();
        this.game.getAlive().addAll(this.game.getPlayers());
        for (PlayerData playerData : this.game.getAlive()) {
            playerData.setFlag(PlayerData.Flags.FEED, false);
            playerData.setFlag(PlayerData.Flags.HEAL, false);

            Player player = playerData.toBukkit();
            player.setGameMode(GameMode.ADVENTURE);
            player.setHealth(20.0);
            player.setFoodLevel(20);
            player.getInventory().clear();

            playerData.setScoreboard(gameScoreboard);
        }
    }

    public PlayerData getPlayer(UUID uuid) {
        return this.game.getPlayers().stream()
                .filter(data -> data.getUUID().equals(uuid))
                .findFirst()
                .orElse(null);
    }

    public PlayerData getPlayer(Player player) {
        return getPlayer(player.getUniqueId());
    }

    public void broadcast(String message) {
        this.game.getPlayers().forEach(player -> player.sendMessage(message));
    }

    public void broadcastFormatted(String message, String... args) {
        broadcast(Lang.get(this.game.getName(), message, args));
    }

    public void broadcastSound(Sound sound, float pitch) {
        SoundUtil.sendAll(this.game.getPlayers(), sound, pitch, 1.0f);
    }

    public void actionbar(String message) {
        this.game.getPlayers().forEach(data -> TitleUtil.sendActionBar(data.toBukkit(), message));
    }

    public void updateScoreboardLine(int line, String newLine) {
        this.game.getPlayers().forEach(data -> {
            ScoreboardWrapper wrapper = data.getScoreboardWrapper();
            wrapper.setLine(line, newLine);
        });
    }

    public int getTime() {
        Game.State state = this.game.getState();
        switch (state) {
            case PRE_STARTED: return this.pregameTime;
            case STARTED: return this.gameTime;
            case STOPPED:
            case ENDED:
            case LOBBY:
            default: return this.lobbyTime;
        }
    }

    public boolean isEmpty() {
        return this.game.getPlayers().size() < this.game.getMinPlayers();
    }

    public boolean isFull() {
        return this.game.getPlayers().size() >= this.game.getMaxPlayers();
    }

    public String getName() {
        return this.getGame().getName() + " #" + this.getId();
    }

//    protected void setGame(Game game) { this.game = game; }
//    protected Hub getPlugin() { return this.plugin; }
//    protected GameManager getGameManager() { return this.gameManager; }
//    protected PlayerManager getPlayerManager() { return this.playerManager; }

}
