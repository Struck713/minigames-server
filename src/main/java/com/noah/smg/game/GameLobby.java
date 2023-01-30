package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapData;
import com.noah.smg.game.map.MapManager;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.game.payout.Payout;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameLobbyScoreboard;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.scoreboard.boards.LobbyScoreboard;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.player.PlayerUtil;
import com.noah.smg.util.player.SoundUtil;
import com.noah.smg.util.player.TitleUtil;
import lombok.Getter;
import org.apache.commons.lang.StringUtils;
import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

public class GameLobby {

    private static class Fireworks extends BukkitRunnable {

        private int timer;

        public Fireworks() {
            this.timer = 3;
        }

        @Override
        public void run() {
            new BukkitRunnable() {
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
                        timer = 5;
                        this.cancel();
                        return;
                    }
                    timer--;
                }
            };
        }

    }

    public static ItemBuilder VOTING_ITEM = new ItemBuilder(Material.PAPER).name(ServerConstants.PRIMARY_COLOR + "Vote");
    public static ItemBuilder KIT_ITEM = new ItemBuilder(Material.CHEST_MINECART).name(ServerConstants.PRIMARY_COLOR + "Kits");

    private Hub hub;
    @Getter private int id;
    @Getter private Game game;
    @Getter private MapManager mapManager;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    private GameHandler gameHandler;

    private BukkitTask loop;

    private int lobbyTime;
    private int gameTime;
    private int pregameTime;
    private int endTime;

    private boolean mapVoting;
    private int votingTime;

    private boolean forced = false;

    public GameLobby(Hub hub, GameHandler gameHandler, PlayerManager playerManager, StatisticsManager statisticsManager, int id, Game game) {
        this.endTime = 10;
        this.id = id;
        this.game = game;
        this.hub = hub;
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
        this.mapManager = new MapManager(hub, gameHandler, playerManager, this);
    }

    public void loop() {
        this.game.load();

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
                        if (lobbyTime != game.getLobbyTime()) lobbyTime = game.getLobbyTime();
                        updateScoreboardLine(14, ChatColor.WHITE + "Waiting for players...");
                        return;
                    }

                    updateScoreboardLine(14, ChatColor.WHITE + "Game starting in " + ServerConstants.PRIMARY_COLOR + (lobbyTime--) + "s");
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
                        broadcastFormatted("Freeze", "You cannot move.");
                        game.setState(Game.State.PRESTARTED);
                        game.start();
                    }
                }

                if (state == Game.State.PRESTARTED) {
                    pregameTime--;
                    actionbar(ChatColor.GRAY + "You will unfreeze in " + ChatColor.WHITE + pregameTime + ChatColor.GRAY + " seconds");
                    if (pregameTime <= 0) {
                        broadcastFormatted("Freeze", "You cannot move.");
                        game.preUpdate();
                        game.setState(Game.State.STARTED);
                    }
                }

                if (state == Game.State.STARTED) {
                    if (isEmpty() || gameTime <= 0) game.setState(Game.State.ENDED);
                    gameTime--;
                    game.update();
                }

                if (state == Game.State.ENDED) {
                    if (endTime == 10) {
                        PlayerData winner = null;
                        if (game.getWinner() == null) {
                            if (!game.getAlive().isEmpty()) winner = game.getAlive().get(0);
                        } else {
                            winner = getPlayer(game.getWinner());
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

                        PlayerInventory inventory = bukkitPlayer.getInventory();
                        inventory.setItem(0, GameLobby.VOTING_ITEM.build());
                        inventory.setItem(1, GameLobby.KIT_ITEM.build());

                        player.setFlag(PlayerData.Flags.FEED, PlayerData.Flags.FEED.getDefault());
                        player.setFlag(PlayerData.Flags.HEAL, PlayerData.Flags.HEAL.getDefault());

                        bukkitPlayer.teleport(gameLobby);

                        statisticsManager.addGameStatistic(player, game.getName(), game.isWinner(player));
                        Payout payout = game.getPayout(player);
                        payout.payout();

                        player.getScoreboardWrapper().setType(new GameLobbyScoreboard(game, id));
                    }

                    game.setState(Game.State.LOBBY);
                    new Fireworks().runTaskTimer(hub, 0l, 20l);

                    Map map = game.getSelectedMap();
                    map.unload();
                    mapManager.reset();
                }
            }
        }.runTaskTimer(this.hub, 20L, 20L);
    }

    public void join(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();

        player.setScoreboard(new GameLobbyScoreboard(game, id));

        PlayerUtil.reset(bukkitPlayer);
        player.setFlag(PlayerData.Flags.GAME, true);
        player.setDefaultFlag(PlayerData.Flags.FEED, PlayerData.Flags.HEAL);

        game.getPlayers().add(player);

        if (this.game.getState() != Game.State.LOBBY) {
            bukkitPlayer.setGameMode(GameMode.SPECTATOR);
            bukkitPlayer.teleport(game.getPlayers().get(0).toBukkit().getLocation());
            this.game.getDead().add(player);
            return;
        }

        bukkitPlayer.setGameMode(GameMode.SURVIVAL);
        bukkitPlayer.teleport(ServerConstants.getGameLobbyLocation());

        PlayerInventory inventory = bukkitPlayer.getInventory();
        inventory.setItem(0, GameLobby.VOTING_ITEM.build());
        inventory.setItem(1, GameLobby.KIT_ITEM.build());

        if (this.game.hasKitManager()) {
            KitManager kitManager = this.game.getKitManager();
            kitManager.select(player, kitManager.getDefaultKit());
        }

        this.broadcast(ChatColor.WHITE + player.getDisplayName() + ChatColor.GRAY + " joined the lobby.");
    }

    public void leave(PlayerData player) {
        this.game.getDead().remove(player);
        this.game.getAlive().remove(player);
        this.game.getPlayers().remove(player);

        if (this.game.hasKitManager()) this.game.getKitManager().clear(player); //clear active kit
        this.broadcast(ChatColor.WHITE + player.getDisplayName() + ChatColor.GRAY + " left the lobby.");

        Player bukkitPlayer = player.toBukkit();
        player.setScoreboard(new LobbyScoreboard());

        player.setFlag(PlayerData.Flags.GAME, false);
        player.setDefaultFlag(PlayerData.Flags.FEED, PlayerData.Flags.HEAL);

        bukkitPlayer.teleport(ServerConstants.getSpawnLocation());
        PlayerUtil.reset(bukkitPlayer);
        PlayerUtil.giveJoinItems(bukkitPlayer);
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
        MapData mapData = map.getData();
        String mapName = mapData.getName();
        this.game.setSelectedMap(map);

        broadcast("Selected the map: " + ChatColor.WHITE + mapName + ChatColor.GRAY + " by " + ChatColor.WHITE + mapData.authors());
        updateScoreboardLine(9, ChatColor.WHITE + "Map: " + ServerConstants.PRIMARY_COLOR + mapName);

        this.mapVoting = true;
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

    public void broadcast(String message, String... args) {
        this.broadcastFormatted(this.game.getName(), message, args);
    }

    public void broadcastFormatted(String module, String message, String... args) {
        this.game.getPlayers().forEach(data -> data.sendMessage(Lang.get(module, message, args)));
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

    public boolean isEmpty() {
        return this.game.getPlayers().size() < this.game.getMinPlayers();
    }

    public boolean isFull() {
        return this.game.getPlayers().size() >= this.game.getMaxPlayers();
    }

    public String getPlayerList() {
        List<String> players = this.game.getPlayers().stream().map(PlayerData::getName).collect(Collectors.toList());
        return players.isEmpty() ? "None" : StringUtils.join(players, ", ");
    }

    public String getName() {
        return this.getGame().getName() + " #" + this.getId();
    }

}
