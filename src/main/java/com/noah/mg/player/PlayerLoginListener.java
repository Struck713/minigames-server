package com.noah.mg.player;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

import com.noah.mg.ServerConstants;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.hub.HubItems;
import com.noah.mg.hub.LobbyScoreboard;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.player.PlayerUtil;
import com.noah.mg.util.player.TitleUtil;

public class PlayerLoginListener implements Listener {

    private PlayerManager playerManager;
    private PlayerTransport playerTransport;
    private UUIDManager uuidManager;
    private PunishmentManager punishmentManager;
    private CosmeticManager cosmeticManager;
    private LogManager logManager;
    private StatisticsManager statisticsManager;
    private DatabaseExecutor database;

    private static final long LOGIN_SECONDS = 30;
    private static final String LOAD_FAILED = "Your profile could not be loaded. Please try again in a moment.";

    private final PendingLogins<LoginData> pendingLogins = new PendingLogins<>(TimeUnit.MINUTES.toMillis(5));

    public PlayerLoginListener(PlayerManager playerManager,
                               PlayerTransport playerTransport,
                               UUIDManager uuidManager,
                               LogManager logManager,
                               CosmeticManager cosmeticManager,
                               PunishmentManager punishmentManager,
                               StatisticsManager statisticsManager,
                               DatabaseExecutor database) {
        this.playerManager = playerManager;
        this.playerTransport = playerTransport;
        this.uuidManager = uuidManager;
        this.punishmentManager = punishmentManager;
        this.cosmeticManager = cosmeticManager;
        this.logManager = logManager;
        this.statisticsManager = statisticsManager;
        this.database = database;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        UUID uuid = event.getUniqueId();
        LoginData data;
        try {
            // Queued behind any writes from the last time they were online.
            data = this.database.submit(() -> this.read(uuid)).get(LOGIN_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException | RejectedExecutionException e) {
            // Letting them in with an empty profile would overwrite the stored one.
            Bukkit.getLogger().log(Level.SEVERE, "Could not load " + uuid + " for login", e);
            event.setKickMessage(LOAD_FAILED);
            event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_OTHER);
            return;
        }

        // we do this to allow any player to log in, no matter the player count!
        if (!data.punishments().isBanned()) {
            this.pendingLogins.put(uuid, data, System.currentTimeMillis());
            event.setLoginResult(AsyncPlayerPreLoginEvent.Result.ALLOWED);
            return;
        }

        Punishment punishment = data.punishments().getBan();
        event.setKickMessage(punishment.toString());
        event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_OTHER);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogin(PlayerLoginEvent event) {
        if (event.getResult() != PlayerLoginEvent.Result.ALLOWED) this.pendingLogins.discard(event.getPlayer().getUniqueId());
    }

    /** Runs on the database thread. */
    private LoginData read(UUID uuid) {
        return new LoginData(
                this.playerManager.findStoredPlayer(uuid).now(),
                this.statisticsManager.findTimeStatistics(uuid).now(),
                this.punishmentManager.find(uuid).now(),
                this.cosmeticManager.findActive(uuid).now());
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        event.setJoinMessage(null);

        final Player player = event.getPlayer();
        final UUID uuid = player.getUniqueId();

        final Location spawn = ServerConstants.getSpawnLocation();
        player.teleport(spawn);
        PlayerUtil.reset(player);

        LoginData data = this.pendingLogins.take(uuid, System.currentTimeMillis());
        if (data != null) {
            this.finishJoin(player, data);
            return;
        }

        // No pre-login: the plugin was reloaded, or what was read is out of date.
        this.database.prepare("load " + uuid, () -> this.read(uuid)).then(loaded -> {
            if (Bukkit.getPlayer(uuid) != player || this.playerManager.getByUUID(uuid) != null) return;
            this.finishJoin(player, loaded);
        }, () -> player.kickPlayer(LOAD_FAILED));
    }

    private void finishJoin(Player player, LoginData data) {
        UUID uuid = player.getUniqueId();
        // First, because it creates the row that a new player's other writes refer to.
        this.uuidManager.record(uuid, player.getName());

        SlimePlayer playerData = this.playerManager.load(player, data);

        // resource pack!
        player.setResourcePack(ServerConstants.RESOURCE_PACK, ServerConstants.RESOURCE_PACK_HASH, "Please accept the resource pack.", true);
        this.playerTransport.updateVisibility(playerData);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);

        Player player = event.getPlayer();
        // A second connection for this account may have read before the save made below.
        this.pendingLogins.discard(player.getUniqueId());
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) return;
        Bukkit.getPluginManager().callEvent(new PlayerDataEvent(playerData, PlayerDataEvent.Status.QUIT_SERVER));
    }

    @EventHandler
    public void onStatusChange(PlayerDataEvent event) {
        PlayerDataEvent.Status status = event.getStatus();
        SlimePlayer playerData = event.getPlayerData();
        Player player = playerData.toBukkit();

        if (status == PlayerDataEvent.Status.JOIN_SERVER) {

            playerData.setScoreboard(new LobbyScoreboard());
            HubItems.give(player);
            playerData.addExperience(0);

            playerData.getStoredCosmetics().forEach((type, name) -> {
                Cosmetic cosmetic = this.cosmeticManager.getCosmetic(type, name);
                if (cosmetic != null) playerData.setActiveCosmetic(cosmetic);
            });

            // set tablist
            player.setPlayerListHeaderFooter(
                    "\n" +  ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + ServerConstants.SERVER_NAME + "\n",
                    "\n" + ChatColor.GRAY + "Current games available:\n" + GameItems.listNames() + "\n");

            this.playerManager.sendStaffMessage(SlimeRank.MEMBER, "Join", ChatColor.WHITE + player.getName() + ChatColor.GRAY + " joined.");
            this.logManager.log(new LogData(playerData.getUUID(), new Date(), "[JOINED]", LogData.Flags.STATUS));

            TitleUtil.sendTitle(player,
                    ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + ServerConstants.SERVER_NAME,
                    ChatColor.WHITE + "Welcome back, " + playerData.getDisplayName(ChatColor.WHITE) + "!");
            return;
        }

        if (status == PlayerDataEvent.Status.QUIT_SERVER) {
            if (playerData.isGame()) {
                Game game = playerData.getGame();
                if (game.getState() == Game.State.STARTED) game.kill(playerData, "died");
                game.getLobby().leave(playerData);
            }

            playerData.destroyActiveCosmetics();
            this.playerManager.saveAndRemove(playerData);
            this.playerManager.sendStaffMessage(SlimeRank.MEMBER, "Leave", ChatColor.WHITE + player.getName() + ChatColor.GRAY + " left.");
            this.logManager.log(new LogData(playerData.getUUID(), new Date(), "[LEFT]", LogData.Flags.STATUS));
        }
    }

    @EventHandler
    public void onResourcePack(PlayerResourcePackStatusEvent event) {
        PlayerResourcePackStatusEvent.Status status = event.getStatus();
        Player player = event.getPlayer();
        if (status == PlayerResourcePackStatusEvent.Status.ACCEPTED) return;
        if (status == PlayerResourcePackStatusEvent.Status.DOWNLOADED) return;
        if (status == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED) {
            SlimePlayer playerData = this.playerManager.getByPlayer(player);
            if (playerData == null) return;
            Bukkit.getPluginManager().callEvent(new PlayerDataEvent(playerData, PlayerDataEvent.Status.JOIN_SERVER));
            return;
        }

        player.kickPlayer("Resource pack failed to load. Please try rejoining.");
    }

}
