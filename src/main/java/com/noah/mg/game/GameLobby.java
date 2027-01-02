package com.noah.mg.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapInformation;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.game.map.MapStore;
import com.noah.mg.game.menu.MapVoteInventory;
import com.noah.mg.game.payout.Payout;
import com.noah.mg.listeners.events.PlayerDataEvent;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.StatisticsManager;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameLobbyScoreboard;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import com.noah.mg.util.Events;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemId;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.player.PlayerUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

public class GameLobby {

    public static class Fireworks extends BukkitRunnable {

        private int timer;

        public Fireworks() {
            this.timer = 4;
        }

        @Override
        public void run() {
            Random random = new Random();
            World gameLobbyWorld = Bukkit.getWorld(ServerConstants.GAMELOBBY_WORLD);
            for (MapPoint fireworkPoint : ServerConstants.GAMELOBBY_FIREWORK_SPAWNS) {
                Location location = fireworkPoint.toLocation(gameLobbyWorld);
                Firework firework = gameLobbyWorld.spawn(location, Firework.class);
                FireworkMeta meta = firework.getFireworkMeta();
                meta.setPower(random.nextInt(2));
                meta.addEffect(FireworkEffect.builder()
                        .withColor(Color.GREEN, Color.LIME, Color.WHITE, Color.GRAY)
                        .with(random.nextBoolean() ? FireworkEffect.Type.BALL : FireworkEffect.Type.BALL_LARGE)
                        .withTrail()
                        .withFlicker()
                        .build()
                );
                firework.setFireworkMeta(meta);
            }

            if (timer <= 0) {
                timer = 4;
                this.cancel();
                return;
            }
            timer--;
        }

    }

    private static ItemStack VOTING_ITEM = new ItemBuilder(Material.PAPER).name(ServerConstants.PRIMARY_COLOR + "Vote").id(ItemId.LOBBY_VOTE).build();
    private static ItemStack KIT_ITEM = new ItemBuilder(Material.CHEST_MINECART).name(ServerConstants.PRIMARY_COLOR + "Kits").id(ItemId.LOBBY_KITS).build();
    //private static ItemStack INFO_ITEM = new ItemBuilder(Material.BOOK).name(ServerConstants.PRIMARY_COLOR + "How To Play").build();

    private Hub plugin;
    @Getter private int id;
    @Getter private Game game;

    @Getter @Setter(AccessLevel.PACKAGE) private MapStore mapStore;
    private java.util.Map<SlimePlayer, MapInformation> votes;
    @Getter private MapVoteInventory mapVoteInventory;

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

    public GameLobby(Hub plugin,
                     GameManager gameManager,
                     PlayerManager playerManager,
                     StatisticsManager statisticsManager,
                     Game game,
                     int id,
                     MapStore mapStore) {
        this.endTime = 10;
        this.id = id;

        this.game = game;

        this.plugin = plugin;
        this.gameManager = gameManager;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;

        this.mapStore = mapStore;
        this.votes = new HashMap<>();
        this.mapVoteInventory = new MapVoteInventory(this.plugin, this.playerManager, this);
    }

    public void loop() {
        this.game.load();

        this.game.setPlayers(new ArrayList<>());
        this.game.setAlive(new ArrayList<>());
        this.game.setSpectators(new ArrayList<>());

        this.game.setState(Game.State.LOBBY);

        this.lobbyTime = this.game.getLobbyTime();
        this.gameTime = this.game.getGameTime();
        this.pregameTime = this.game.getPregameTime();
        this.votingTime = this.game.getLobbyTime() - 10;

        this.game.setTrackedTime(new HashMap<>());

        this.loop = new BukkitRunnable() {
            public void run() {
                Game.State state = game.getState();
                if (state == Game.State.LOBBY) {
                    if (isEmpty()) {
                        if (lobbyTime != game.getLobbyTime()) reset();
                        updateScoreboardLine(15, ChatColor.WHITE + "Waiting for players...");
                        return;
                    }

                    if (getMapStore().hasNoMaps()) {
                        actionbar(ChatColor.RED.toString() + ChatColor.BOLD + "ERROR: " + ChatColor.RESET + "No maps found. Please contact an administrator.");
                        updateScoreboardLine(15, ChatColor.WHITE + "Game will not start.");
                        return;
                    }

                    updateScoreboardLine(15, ChatColor.WHITE + "Game starting in " + ServerConstants.PRIMARY_COLOR + (--lobbyTime) + "s");
                    votingTime--;
                    if (votingTime <= 0 && !mapVoting) forceMap(highestVoted());
                    if (lobbyTime % 15 == 0) broadcastSound(Sound.BLOCK_TRIPWIRE_CLICK_ON, 1.0f);
                    if (lobbyTime <= 10) broadcastSound(Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f);
                    if (lobbyTime <= 0) {
                        setupPlayers();

                        MapInformation current = game.getMap().getInformation();
                        broadcast(ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + "-----------------------------");
                        broadcast(" ");
                        broadcast(ChatColor.WHITE + current.getName() + ChatColor.GRAY + " by " + ChatColor.WHITE + current.listAuthors());
                        broadcast(ChatColor.WHITE + current.getDescription());
                        broadcast(" ");
                        broadcast(ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + "-----------------------------");
                        broadcastFormatted("You cannot move.");

                        game.setState(pregameTime == 0 ? Game.State.STARTED : Game.State.PRE_STARTED);
                        game.setSoloMode(game.getAlive().size() <= 1); // if there is 1 player, solo mode!
                        game.start();
                    }
                }

                if (state == Game.State.PRE_STARTED) {
                    pregameTime--;
                    actionbar(ChatColor.GRAY + "You will unfreeze in " + ChatColor.WHITE + pregameTime + ChatColor.GRAY + " seconds");
                    if (pregameTime <= 0) {
                        broadcastFormatted("You can now move.");
                        game.preUpdate();

                        game.setState(Game.State.STARTED);
                        game.setStartTime(System.currentTimeMillis());
                    }
                }

                if (state == Game.State.STARTED) {
                    if (isEmpty() || gameTime <= 0) game.setState(Game.State.ENDED);
                    if (!game.isUnending()) gameTime--;
                    game.update();
                }

                if (state == Game.State.ENDED) {
                    if (endTime == 10) {
                        List<SlimePlayer> winners = game.getWinners();
                        if (winners == null) {
                            if (!game.getAlive().isEmpty()) winners = game.getAlive();
                            game.setWinners(winners);
                        }

                        String winnersList = game.listWinners();
                        for (SlimePlayer player : game.getPlayers()) {
                            Player bukkitPlayer = player.toBukkit();
                            bukkitPlayer.setGameMode(GameMode.SPECTATOR);
                            TitleUtil.sendTitle(bukkitPlayer, ChatColor.GREEN + "Game Over", winnersList, 1, 3, 1);
                        }
                    }
                    endTime--;
                    if (endTime <= 0) game.setState(Game.State.STOPPED);
                }

                if (state == Game.State.STOPPED) {
                    // payouts read round state that stop() throws away
                    java.util.Map<SlimePlayer, Payout> payouts = new HashMap<>();
                    for (SlimePlayer player : game.getPlayers()) {
                        if (!game.getSpectators().contains(player)) payouts.put(player, game.getPayout(player));
                    }
                    game.stop();

                    Location gameLobby = ServerConstants.getGameLobbyLocation();
                    for (SlimePlayer player : game.getPlayers()) {
                        Player bukkitPlayer = player.toBukkit();

                        PlayerUtil.reset(bukkitPlayer);
                        PlayerUtil.giveJoinItems(bukkitPlayer);

                        PlayerInventory inventory = bukkitPlayer.getInventory();
                        inventory.setItem(0, GameLobby.VOTING_ITEM);
                        inventory.setItem(1, GameLobby.KIT_ITEM);
                        inventory.setItem(7, ItemUtil.createBook(ServerConstants.PRIMARY_COLOR + "How To Play", game.getName()));

                        bukkitPlayer.teleport(gameLobby);

                        if (!game.getSpectators().contains(player)) {
                            statisticsManager.addGameStatistic(player, game.getName(), game.isWinner(player));
                            payouts.get(player).payout();
                        } else Payout.dontPayout(player);

                        player.setScoreboard(new GameLobbyScoreboard(game, id));
                        player.getScoreboardWrapper().resetTeams();
                    }

                    lobbyTime = game.getLobbyTime();
                    pregameTime = game.getPregameTime();
                    gameTime = game.getGameTime();
                    votingTime = game.getLobbyTime() - 10;

                    mapVoting = false;
                    forced = false;
                    endTime = 10;

                    game.setAlive(new ArrayList<>());
                    game.setSpectators(new ArrayList<>());

                    game.setState(Game.State.LOBBY);
                    game.setWinners(Collections.emptyList());
                    game.setTrackedTime(new HashMap<>());
                    new Fireworks().runTaskTimer(plugin, 0l, 20l);

                    Map map = game.getMap();
                    map.unload();

                    votes.clear();
                }
            }
        }.runTaskTimer(this.plugin, 20L, 20L);
    }

    public void join(SlimePlayer player) {
        player.setGame(this.getGame());

        Player bukkitPlayer = player.toBukkit();
        player.setScoreboard(new GameLobbyScoreboard(game, id));

        PlayerUtil.reset(bukkitPlayer);
        PlayerUtil.giveJoinItems(bukkitPlayer);

        this.game.getPlayers().add(player);

        if (this.game.hasKitManager()) {
            KitManager kitManager = this.game.getKitManager();
            kitManager.select(player, kitManager.getDefaultKit());
        }

        if (this.game.getState() != Game.State.LOBBY) {
            bukkitPlayer.setGameMode(GameMode.SPECTATOR);
            bukkitPlayer.teleport(game.getPlayers().get(0).toBukkit().getLocation());
            this.game.getSpectators().add(player);

            player.setScoreboard(game.getGameScoreboard());
            return;
        }

        bukkitPlayer.setGameMode(GameMode.SURVIVAL);
        bukkitPlayer.teleport(ServerConstants.getGameLobbyLocation());

        PlayerInventory inventory = bukkitPlayer.getInventory();
        inventory.setItem(0, GameLobby.VOTING_ITEM);
        inventory.setItem(1, GameLobby.KIT_ITEM);
        inventory.setItem(7, ItemUtil.createBook(ServerConstants.PRIMARY_COLOR + "How To Play", game.getName()));

        this.broadcastFormatted("%s joined the lobby.", player.getDisplayName());
        Events.call(new PlayerDataEvent(player, PlayerDataEvent.Status.JOIN_GAME));
    }

    public void leave(SlimePlayer player) {
        this.game.getPlayers().remove(player);
        this.votes.remove(player);

        if (game.getState() != Game.State.LOBBY) {
            this.game.leave(player);

            this.game.getSpectators().remove(player);
            this.game.getAlive().remove(player);
        }

        if (this.game.hasKitManager()) this.game.getKitManager().clear(player); //clear active kit
        this.broadcastFormatted("%s left the lobby.", player.getDisplayName());

        player.setGame(null);
        Events.call(new PlayerDataEvent(player, PlayerDataEvent.Status.QUIT_GAME));
    }

    public void reset() {
        this.lobbyTime = this.game.getLobbyTime();
        this.gameTime = this.game.getGameTime();
        this.pregameTime = this.game.getPregameTime();
        this.votingTime = this.game.getLobbyTime() - 10;
        this.mapVoting = false;
        this.forced = false;

        if (!this.votes.isEmpty()) this.votes.clear();
    }

    public boolean force(int time) {
        if (forced) return true;
        this.forced = true;
        this.lobbyTime = time;

        //force map voting
        forceMap(highestVoted());
        return false;
    }

    public void forceMap(MapInformation mapInformation) {
        if (mapVoting) return;

        broadcastFormatted("Selected the map: %s by %s", mapInformation.getName(), mapInformation.listAuthors());
        updateScoreboardLine(9, ChatColor.WHITE + "Map: " + ServerConstants.PRIMARY_COLOR + mapInformation.getName());

        this.mapVoting = true;
        this.votingTime = 0;

        Map map = mapInformation.load(this);
        this.game.setMap(map);
    }

    public void setupPlayers() {
        GameScoreboard gameScoreboard = this.getGame().getGameScoreboard();
        this.game.getAlive().addAll(this.game.getPlayers());
        for (SlimePlayer playerData : this.game.getAlive()) {
            Player player = playerData.toBukkit();
            player.setGameMode(GameMode.ADVENTURE);
            player.setHealth(20.0);
            player.setFoodLevel(20);
            player.getInventory().clear();

            playerData.setScoreboard(gameScoreboard);
            playerData.getScoreboardWrapper().resetTeams();
        }
    }

    public boolean vote(SlimePlayer player, MapInformation map) {
        if (map.equals(this.votes.get(player))) return false;
        this.votes.put(player, map);

        this.mapVoteInventory.update();
        return true;
    }

    public MapInformation highestVoted() {
        MapInformation top = null;
        int topVotes = 0;
        for (MapInformation map : this.mapStore.getMaps()) {
            int votes = this.getVotes(map);
            if (votes >= topVotes) {
                top = map;
                topVotes = votes;
            }
        }
        return top;
    }

    public int getVotes(MapInformation map) {
        return (int) this.votes.values()
                .stream()
                .filter(map::equals)
                .count();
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

    public String getName() { return this.getName(false); }
    public String getName(boolean alphanumeric) {
        if (alphanumeric) return this.getName().replaceAll("[^a-zA-Z0-9]", "_");
        return this.getGame().getName() + " #" + this.getId();
    }

//    protected void setGame(Game game) { this.game = game; }
//    protected Hub getPlugin() { return this.plugin; }
//    protected GameManager getGameManager() { return this.gameManager; }
//    protected PlayerManager getPlayerManager() { return this.playerManager; }

}
