package com.noah.mg.player;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.PlayerRepository;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** The online players, and loading and saving what is stored about them. */
public class PlayerManager {

    private PlayerRepository repository;
    @Getter private final DatabaseExecutor database;
    private StatisticsManager statisticsManager;
    // Concurrent because chat looks players up off the main thread.
    private final Map<UUID, SlimePlayer> players = new ConcurrentHashMap<>();

    public PlayerManager(PlayerRepository repository,
                         StatisticsManager statisticsManager,
                         DatabaseExecutor database) {
        this.repository = repository;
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

    /** @return an unmodifiable snapshot of the online players, in no particular order. */
    public List<SlimePlayer> getPlayers() {
        return List.copyOf(this.players.values());
    }
}
