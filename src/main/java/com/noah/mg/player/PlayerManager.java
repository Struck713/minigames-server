package com.noah.mg.player;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.PlayerRepository;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameLobby;
import com.noah.mg.hub.HubItems;
import com.noah.mg.hub.LobbyScoreboard;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.PlayerUtil;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager {

    private Hub plugin;
    private PlayerRepository repository;
    @Getter private final DatabaseExecutor database;
    private LogManager logManager;
    private StatisticsManager statisticsManager;
    // Concurrent because chat looks players up off the main thread.
    private final Map<UUID, SlimePlayer> players = new ConcurrentHashMap<>();

    public PlayerManager(Hub plugin, PlayerRepository repository,
                         LogManager logManager,
                         StatisticsManager statisticsManager,
                         DatabaseExecutor database) {
        this.plugin = plugin;
        this.repository = repository;
        this.logManager = logManager;
        this.statisticsManager = statisticsManager;
        this.database = database;
    }

    /** @return the online player, or {@code null} if their data is not loaded, for example just after they left. */
    public SlimePlayer getByUUID(UUID uuid) {
        return this.players.get(uuid);
    }

    /** @return the online player, or {@code null} as for {@link #getByUUID}. */
    public SlimePlayer getByPlayer(Player player) {
        return this.getByUUID(player.getUniqueId());
    }

    public SlimePlayer getByName(String name) {
        for (final SlimePlayer player : this.players.values()) {
            final Player bukkitPlayer = player.toBukkit();
            if (bukkitPlayer != null && bukkitPlayer.getName().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    /** Brings a joining player online from what was read for them beforehand. */
    public SlimePlayer load(Player player, LoginData data) {
        SlimePlayer playerData = data.player();

        playerData.setPlayer(player);
        playerData.setEdit(false);
        playerData.setMute(data.punishments().getMute());
        playerData.getStoredCosmetics().clear();
        for (Cosmetic.Serialized cosmetic : data.cosmetics()) {
            playerData.getStoredCosmetics().put(cosmetic.getType(), cosmetic.getName());
        }

        StatisticsManager.TimeStatistics timeStats = data.timeStatistics();
        timeStats.setLast(System.currentTimeMillis());
        playerData.setTimeStatistics(timeStats);
        StatisticsManager.TimeStatistics stored = new StatisticsManager.TimeStatistics(timeStats.getOnline(), timeStats.getLast());
        this.database.write("save the join time of " + playerData.getUUID(),
                () -> this.statisticsManager.setTimeStatistics(playerData, stored));

        this.players.put(playerData.getUUID(), playerData);
        return playerData;
    }

    public SlimePlayer loadOfflinePlayer(UUID uuid) {
        SlimePlayer stored = this.repository.find(uuid);
        return stored == null ? new SlimePlayer(uuid) : stored;
    }

    /** Queues a write of everything held in memory. The player stays online. */
    public void save(SlimePlayer playerData) {
        StatisticsManager.TimeStatistics timeStats = playerData.getTimeStatistics();
        timeStats.compute();

        // Copied now: the database thread must not see later changes.
        StatisticsManager.TimeStatistics time = new StatisticsManager.TimeStatistics(timeStats.getOnline(), timeStats.getLast());
        SlimePlayer snapshot = playerData.snapshot();
        this.database.write("save player " + snapshot.getUUID(), () -> {
            this.statisticsManager.setTimeStatistics(snapshot, time);
            this.repository.save(snapshot);
        });
    }

    /** For a player who is leaving: saves them, then forgets them. */
    public void saveAndRemove(SlimePlayer playerData) {
        this.save(playerData);

        this.players.remove(playerData.getUUID());
        playerData.destroy();
    }

    public void saveAll() {
        this.players.values().forEach(this::save);
    }

    public void sendStaffMessage(SlimeRank lowest, String module, String message, String... args) {
        String staffMessage = Lang.important(module, message, args);
        for (final SlimePlayer player : this.players.values()) {
            if (player.getRank().getPower() >= lowest.getPower()) player.sendMessage(staffMessage);
        }
    }

    public void transport(SlimePlayer player) {
        if (!player.isGame()) {
            player.sendMessage(Lang.wrong("Transport", "You are already in the hub!"));
            return;
        }

        this.leaveGame(player);
        Player bukkitPlayer = player.toBukkit();
        PlayerUtil.reset(bukkitPlayer);
        HubItems.give(bukkitPlayer);

        player.setScoreboard(new LobbyScoreboard());
        player.teleport(ServerConstants.getSpawnLocation());
        this.updateVisibility(player);

        player.sendMessage(Lang.get("Transport", "You returned to the hub."));
    }

    public void transport(SlimePlayer player, SlimePlayer target) {
        if (isSameLocation(player, target)) {
            player.sendMessage(Lang.wrong("Transport", "You are already in the same lobby as %s!", target.getName()));
            return;
        }

        player.sendMessage(Lang.get("Transport", "You were sent to %s.", target.getName()));
        if (target.isGame()) {
            this.transport(player, target.getGame().getLobby());
            return;
        }
        this.transport(player);
    }

    public void transport(SlimePlayer player, GameLobby lobby) {
        if (isSameLocation(player, lobby.getGame())) {
            player.sendMessage(Lang.wrong("Transport", "You are already in that game lobby."));
            return;
        }

        SlimeRank requiredRank = lobby.getGame().getRequiredRank();
        if (requiredRank.getPower() > player.getRank().getPower()) {
            player.sendMessage(Lang.wrong("Transport", "This lobby requires you to be ranked %s or higher!", requiredRank.getPrefix()));
            return;
        }

        if (player.isGame()) this.leaveGame(player);

        player.setParkour(null); // clear parkour
        player.sendMessage(Lang.get("Transport", "You are being sent to " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
        lobby.join(player);

        this.updateVisibility(player);
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[JOINED: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    private boolean isSameLocation(SlimePlayer player, Game game) { return player.isGame() && player.getGame().equals(game); }
    private boolean isSameLocation(SlimePlayer player, SlimePlayer target) { return !(target.isGame() || player.isGame()) || isSameLocation(player, target.getGame()); }

    private void leaveGame(SlimePlayer player) {
        Game game = player.getGame();
        GameLobby lobby = game.getLobby();

        lobby.leave(player);
        player.sendMessage(Lang.get("Game", "You left " + ChatColor.WHITE + lobby.getName() + ChatColor.GRAY + "."));
        this.logManager.log(new LogData(player.getUUID(), new Date(), "[LEFT: " + lobby.getName() + "]", LogData.Flags.STATUS));
    }

    public void updateVisibility(SlimePlayer playerData) {
        Player bukkitPlayer = playerData.toBukkit();
        initialHide(bukkitPlayer);

        Game game = playerData.getGame();
        if (game == null) {
            this.players.values()
                    .stream()
                    .filter(player -> !player.isGame())
                    .map(SlimePlayer::toBukkit)
                    .forEach(player -> {
                        showPlayer(player, bukkitPlayer);
                        showPlayer(bukkitPlayer, player);
                    });
            return;
        }

        game.getPlayers()
                .stream()
                .map(SlimePlayer::toBukkit)
                .forEach(player -> {
                    showPlayer(player, bukkitPlayer);
                    showPlayer(bukkitPlayer, player);
                });
    }

    private void initialHide(Player player) {
        Bukkit.getOnlinePlayers().forEach(toHide -> {
            hidePlayer(player, toHide);
            hidePlayer(toHide, player);
        });
    }

    private void showPlayer(Player player, Player toShow) {
        if (player.equals(toShow)) return;
        if (player.canSee(toShow)) return;
        player.showPlayer(this.plugin, toShow);
    }

    private void hidePlayer(Player player, Player toHide) {
        if (player.equals(toHide)) return;
        if (!player.canSee(toHide)) return;
        player.hidePlayer(this.plugin, toHide);
    }

    /** @return an unmodifiable snapshot of the online players, in no particular order. */
    public List<SlimePlayer> getPlayers() {
        return List.copyOf(this.players.values());
    }
}
