package com.noah.mg.game;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;

import org.apache.commons.io.FileUtils;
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
import com.noah.mg.game.menu.MapVoteMenu;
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
    private final MapVotes<SlimePlayer, MapInformation> votes = new MapVotes<>();
    private final List<MapVoteMenu> openMapVoteMenus = new ArrayList<>();
    private final Random random = new Random();
    private final LatestTask mapCopy;

    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    private GameManager gameManager;

    private BukkitTask loop;

    public GameLobby(Hub plugin,
                     GameManager gameManager,
                     PlayerManager playerManager,
                     StatisticsManager statisticsManager,
                     Game game,
                     int id,
                     MapStore mapStore) {
        this.id = id;

        this.game = game;

        this.plugin = plugin;
        this.gameManager = gameManager;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;

        this.mapStore = mapStore;
        this.mapCopy = new LatestTask(gameManager.getMapCopyExecutor(), task -> {
            // nothing can be scheduled during shutdown, and there is no one left to hand the map to
            if (plugin.isEnabled()) Bukkit.getScheduler().runTask(plugin, task);
        });
    }

    public void loop() {
        this.game.load();

        this.game.setPlayers(new ArrayList<>());
        this.game.startNewRound();
        this.game.setState(Game.State.LOBBY);

        this.loop = Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 20L, 20L);
    }

    /** Runs once a second. */
    private void tick() {
        switch (this.game.getState()) {
            case LOBBY -> this.tickLobby();
            case PRE_STARTED -> this.tickPreStarted();
            case STARTED -> this.tickStarted();
            case ENDED -> this.tickEnded();
            case STOPPED -> this.finishRound();
        }
    }

    private void tickLobby() {
        Round round = this.game.getRound();
        if (!this.hasEnoughPlayersToStart()) {
            if (round.isCountingDown()) this.reset();
            this.updateScoreboardLine(15, ChatColor.WHITE + "Waiting for players...");
            return;
        }

        if (this.mapStore.hasNoMaps()) {
            this.actionbar(ChatColor.RED.toString() + ChatColor.BOLD + "ERROR: " + ChatColor.RESET + "No maps found. Please contact an administrator.");
            this.updateScoreboardLine(15, ChatColor.WHITE + "Game will not start.");
            return;
        }

        round.countDownLobby();
        round.setVotingSecondsLeft(round.getVotingSecondsLeft() - 1);
        if (round.getVotingSecondsLeft() <= 0 && !round.isMapChosen()) this.forceMap(this.highestVoted());
        if (round.isWaitingForMap()) {
            this.updateScoreboardLine(15, ChatColor.WHITE + "Loading the map...");
            return;
        }

        int secondsLeft = round.getLobbySecondsLeft();
        this.updateScoreboardLine(15, ChatColor.WHITE + "Game starting in " + ServerConstants.PRIMARY_COLOR + secondsLeft + "s");
        if (secondsLeft % 15 == 0) this.broadcastSound(Sound.BLOCK_TRIPWIRE_CLICK_ON, 1.0f);
        if (secondsLeft <= 10) this.broadcastSound(Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f);
        if (secondsLeft <= 0) this.enterPreStarted();
    }

    private void enterPreStarted() {
        this.setupPlayers();

        MapInformation current = this.game.getMap().getInformation();
        this.broadcast(ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + "-----------------------------");
        this.broadcast(" ");
        this.broadcast(ChatColor.WHITE + current.getName() + ChatColor.GRAY + " by " + ChatColor.WHITE + current.listAuthors());
        this.broadcast(ChatColor.WHITE + current.getDescription());
        this.broadcast(" ");
        this.broadcast(ChatColor.GRAY + ChatColor.STRIKETHROUGH.toString() + "-----------------------------");
        this.broadcastFormatted("You cannot move.");

        this.game.setState(this.game.getPregameTime() == 0 ? Game.State.STARTED : Game.State.PRE_STARTED);
        this.game.getRound().setSoloMode(this.game.getAlive().size() <= 1); // if there is 1 player, solo mode!
        this.game.start();
    }

    private void tickPreStarted() {
        Round round = this.game.getRound();
        round.setPregameSecondsLeft(round.getPregameSecondsLeft() - 1);
        this.actionbar(ChatColor.GRAY + "You will unfreeze in " + ChatColor.WHITE + round.getPregameSecondsLeft() + ChatColor.GRAY + " seconds");
        if (round.getPregameSecondsLeft() <= 0) this.enterStarted();
    }

    private void enterStarted() {
        this.broadcastFormatted("You can now move.");
        this.game.preUpdate();

        this.game.setState(Game.State.STARTED);
        this.game.getRound().setStartTime(System.currentTimeMillis());
    }

    private void tickStarted() {
        Round round = this.game.getRound();
        if (round.isOver()) this.game.setState(Game.State.ENDED);
        if (!this.game.isUnending()) round.setGameSecondsLeft(round.getGameSecondsLeft() - 1);
        this.game.update();
    }

    private void tickEnded() {
        Round round = this.game.getRound();
        // games and commands can end a round too, so the first tick here is where it is entered
        if (round.getEndSecondsLeft() == Round.END_SECONDS) this.enterEnded();

        round.setEndSecondsLeft(round.getEndSecondsLeft() - 1);
        if (round.getEndSecondsLeft() <= 0) this.game.setState(Game.State.STOPPED);
    }

    private void enterEnded() {
        if (!this.game.hasDecidedWinners()) this.game.setWinners(this.game.winnersWhenTimeRunsOut());

        String winnersList = this.game.listWinners();
        for (SlimePlayer player : this.game.getPlayers()) {
            this.runSafely("show the game over title to " + player.getUUID(), () -> {
                Player bukkitPlayer = player.toBukkit();
                bukkitPlayer.setGameMode(GameMode.SPECTATOR);
                TitleUtil.sendTitle(bukkitPlayer, ChatColor.GREEN + "Game Over", winnersList, 1, 3, 1);
            });
        }
    }

    /** What a player is owed for a round, worked out while the round's state is still there. */
    private record RoundResult(SlimePlayer player, boolean spectated, boolean won, Payout payout) {}

    /**
     * Leaving STOPPED comes first and every step that can fail is guarded, so nothing
     * here can make the step run again and pay players twice.
     */
    private void finishRound() {
        this.game.setState(Game.State.LOBBY);

        List<RoundResult> results = this.game.getPlayers().stream().map(this::resultFor).toList();
        runSafely("stop the game", this.game::stop);
        Map finishedMap = this.startNewRound();

        for (RoundResult result : results) {
            SlimePlayer player = result.player();
            runSafely("return " + player.getUUID() + " to the lobby", () -> this.returnToLobby(player));
            if (result.spectated()) {
                runSafely("tell " + player.getUUID() + " there is no payout", () -> Payout.dontPayout(player));
                continue;
            }
            runSafely("record the result of " + player.getUUID(), () -> this.statisticsManager.addGameStatistic(player, this.game.getName(), result.won()));
            if (result.payout() != null) runSafely("pay " + player.getUUID(), result.payout()::payout);
        }

        runSafely("start the fireworks", () -> new Fireworks().runTaskTimer(this.plugin, 0L, 20L));
        // last, so nobody is still standing in the world
        this.unload(finishedMap);
    }

    private RoundResult resultFor(SlimePlayer player) {
        boolean spectated = this.game.getSpectators().contains(player);
        Payout[] payout = new Payout[1];
        if (!spectated) runSafely("work out the payout of " + player.getUUID(), () -> payout[0] = this.game.getPayout(player));
        return new RoundResult(player, spectated, this.game.isWinner(player), payout[0]);
    }

    private void returnToLobby(SlimePlayer player) {
        Player bukkitPlayer = player.toBukkit();

        PlayerUtil.reset(bukkitPlayer);
        PlayerUtil.giveJoinItems(bukkitPlayer);

        this.giveLobbyHotbar(bukkitPlayer);

        bukkitPlayer.teleport(ServerConstants.getGameLobbyLocation());

        player.setScoreboard(new GameLobbyScoreboard(this.game, this.id));
        player.getScoreboardWrapper().resetTeams();
    }

    private void giveLobbyHotbar(Player player) {
        PlayerInventory inventory = player.getInventory();
        inventory.setItem(0, GameLobby.VOTING_ITEM);
        inventory.setItem(1, GameLobby.KIT_ITEM);
        inventory.setItem(7, ItemUtil.createBook(ServerConstants.PRIMARY_COLOR + "How To Play", this.game.getName()));
    }

    private void runSafely(String task, Runnable runnable) {
        try {
            runnable.run();
        } catch (RuntimeException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not " + task + " in " + this.getName(), e);
        }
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

        this.giveLobbyHotbar(bukkitPlayer);

        this.broadcastFormatted("%s joined the lobby.", player.getDisplayName());
        Events.call(new PlayerDataEvent(player, PlayerDataEvent.Status.JOIN_GAME));
    }

    public void leave(SlimePlayer player) {
        this.game.getPlayers().remove(player);
        // a menu left open would still vote in this lobby
        List.copyOf(this.openMapVoteMenus).stream()
                .filter(menu -> menu.isViewedBy(player))
                .forEach(menu -> runSafely("close the map vote of " + player.getUUID(), menu::close));
        this.votes.remove(player);
        this.refreshMapVoteMenus();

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
        this.unload(this.startNewRound());
    }

    /**
     * The one way back to a clean lobby.
     * @return the last round's map, which the caller unloads once nobody is in it
     */
    private Map startNewRound() {
        this.mapCopy.cancel(this::deleteWorldFolder);
        Map previousMap = this.game.getMap();
        this.game.startNewRound();
        this.votes.clear();
        this.refreshMapVoteMenus();
        return previousMap;
    }

    private void unload(Map map) {
        if (map != null) this.runSafely("unload the map", map::unload);
    }

    public ForceResult force(int time) {
        Round round = this.game.getRound();
        ForceResult result = ForceResult.of(round.isForced(), this.game.getPlayers().size(), this.game.getMinPlayers(), !this.mapStore.hasNoMaps());
        if (result != ForceResult.FORCED) return result;

        round.setForced(true);
        round.setLobbySecondsLeft(time);

        //force map voting
        forceMap(highestVoted());
        return result;
    }

    public void forceMap(MapInformation mapInformation) {
        Round round = this.game.getRound();
        if (round.isMapChosen()) return;

        broadcastFormatted("Selected the map: %s by %s", mapInformation.getName(), mapInformation.listAuthors());
        updateScoreboardLine(9, ChatColor.WHITE + "Map: " + ServerConstants.PRIMARY_COLOR + mapInformation.getName());

        round.setMapChosen(true);
        round.setVotingSecondsLeft(0);
        this.loadMap(mapInformation);
    }

    /** Copies the map in the background. The round gets it once its world exists. */
    private void loadMap(MapInformation mapInformation) {
        String worldName = this.getName(true);
        // createWorld would hand back this old world instead of loading the new files
        if (Bukkit.getWorld(worldName) != null) {
            this.failMapLoad(mapInformation, new IllegalStateException("The world " + worldName + " is still loaded"));
            return;
        }

        File worldFolder = this.getWorldFolder();
        Class<? extends Map> mapClass = this.game.getMapClass();
        java.util.Map<String, Integer> requiredPoints = this.game.getRequiredPoints();
        this.mapCopy.start(
                () -> mapInformation.copyTo(worldFolder, mapClass, requiredPoints),
                map -> this.openMap(mapInformation, map),
                failure -> this.failMapLoad(mapInformation, failure));
    }

    private void openMap(MapInformation mapInformation, Map map) {
        try {
            mapInformation.createWorld(map, this.getName(true));
            this.game.getRound().setMap(map);
        } catch (RuntimeException e) {
            // a world that got part of the way would block every later load in this lobby
            World world = Bukkit.getWorld(this.getName(true));
            if (world != null) this.runSafely("unload the half loaded map", () -> Bukkit.unloadWorld(world, false));
            this.deleteWorldFolder();
            this.failMapLoad(mapInformation, e);
        }
    }

    /** Leaves the map out for the rest of the round, so that another is chosen. */
    private void failMapLoad(MapInformation mapInformation, Exception failure) {
        this.plugin.getLogger().log(Level.SEVERE, "Could not load the map " + mapInformation.getName() + " in " + this.getName(), failure);
        this.broadcastFormatted("Could not load the map %s.", mapInformation.getName());

        Round round = this.game.getRound();
        round.getFailedMaps().add(mapInformation);
        round.setMapChosen(false);

        if (round.getFailedMaps().containsAll(this.mapStore.getMaps())) {
            this.broadcastFormatted("No map could be loaded, so the countdown is starting again.");
            this.reset();
        }
    }

    private File getWorldFolder() {
        return new File(Bukkit.getWorldContainer(), this.getName(true));
    }

    private void deleteWorldFolder() {
        File worldFolder = this.getWorldFolder();
        try {
            FileUtils.deleteDirectory(worldFolder);
        } catch (IOException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not delete " + worldFolder, e);
        }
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

    public void openMapVoteMenu(SlimePlayer player) {
        this.openMapVoteMenus.add(new MapVoteMenu(this, player));
    }

    public void forgetMapVoteMenu(MapVoteMenu menu) {
        this.openMapVoteMenus.remove(menu);
    }

    private void refreshMapVoteMenus() {
        this.openMapVoteMenus.forEach(menu -> runSafely("refresh a map vote menu", menu::render));
    }

    public boolean vote(SlimePlayer player, MapInformation map) {
        if (!this.votes.vote(player, map)) return false;

        this.refreshMapVoteMenus();
        return true;
    }

    public MapInformation highestVoted() {
        List<MapInformation> candidates = this.mapStore.getMaps().stream()
                .filter(map -> !this.game.getRound().getFailedMaps().contains(map))
                .toList();
        return this.votes.winner(candidates, this.random);
    }

    public int getVotes(MapInformation map) {
        return this.votes.count(map);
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
        Round round = this.game.getRound();
        switch (this.game.getState()) {
            case PRE_STARTED: return round.getPregameSecondsLeft();
            case STARTED: return round.getGameSecondsLeft();
            case STOPPED:
            case ENDED:
            case LOBBY:
            default: return round.getLobbySecondsLeft();
        }
    }

    public boolean hasEnoughPlayersToStart() {
        return this.game.getPlayers().size() >= this.game.getMinPlayers();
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
