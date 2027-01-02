package com.noah.mg.player;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.database.repository.PlayerRepository;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameLobby;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.scoreboard.boards.LobbyScoreboard;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class PlayerManager {

    private Hub plugin;
    private PlayerRepository repository;
    private LogManager logManager;
    private StatisticsManager statisticsManager;
    // Concurrent because chat looks players up off the main thread.
    private final Map<UUID, SlimePlayer> players = new ConcurrentHashMap<>();

    public PlayerManager(Hub plugin, PlayerRepository repository,
                         LogManager logManager,
                         StatisticsManager statisticsManager) {
        this.plugin = plugin;
        this.repository = repository;
        this.logManager = logManager;
        this.statisticsManager = statisticsManager;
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

    public SlimePlayer load(Player player) {
        UUID uuid = player.getUniqueId();
        SlimePlayer playerData = this.loadOfflinePlayer(uuid);

        playerData.setPlayer(player);
        playerData.setEdit(false);

        StatisticsManager.TimeStatistics timeStats = this.statisticsManager.getTimeStatistic(playerData);
        timeStats.setLast(System.currentTimeMillis());
        this.statisticsManager.setTimeStatistics(playerData, timeStats);

        this.players.put(uuid, playerData);
        return playerData;
    }

    public SlimePlayer loadOfflinePlayer(UUID uuid) {
        SlimePlayer stored = this.repository.find(uuid);
        return stored == null ? new SlimePlayer(uuid) : stored;
    }

    /** Stores everything held in memory. The player stays online. */
    public void save(SlimePlayer playerData) {
        StatisticsManager.TimeStatistics timeStats = this.statisticsManager.getTimeStatistic(playerData);
        timeStats.compute();
        this.statisticsManager.setTimeStatistics(playerData, timeStats);

        this.repository.save(playerData);
    }

    /** For a player who is leaving: saves them, then forgets them. */
    public void saveAndRemove(SlimePlayer playerData) {
        this.save(playerData);

        this.players.remove(playerData.getUUID());
        playerData.destroy();
    }

    public void saveAll() {
        for (final SlimePlayer player : this.players.values()) {
            // One failed save must not stop everyone else's from running.
            try {
                this.save(player);
            } catch (RuntimeException e) {
                this.plugin.getLogger().log(Level.SEVERE, "Could not autosave player " + player.getUUID(), e);
            }
        }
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
        PlayerUtil.giveJoinItems(bukkitPlayer);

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
