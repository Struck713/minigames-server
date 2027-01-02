package com.noah.mg.listeners;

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
import com.noah.mg.game.Game;
import com.noah.mg.game.GameItems;
import com.noah.mg.listeners.events.PlayerDataEvent;
import com.noah.mg.player.LoginData;
import com.noah.mg.player.PendingLogins;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.StatisticsManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentData;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.scoreboard.boards.LobbyScoreboard;
import com.noah.mg.util.Events;
import com.noah.mg.util.player.PlayerUtil;
import com.noah.mg.util.player.TitleUtil;

public class PlayerLoginListener implements Listener {

    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private PunishmentManager punishmentManager;
    private CosmeticManager cosmeticManager;
    private LogManager logManager;
    private StatisticsManager statisticsManager;

    private static final long LOGIN_SECONDS = 30;
    private static final String LOAD_FAILED = "Your profile could not be loaded. Please try again in a moment.";

    private final PendingLogins<LoginData> pendingLogins = new PendingLogins<>(TimeUnit.MINUTES.toMillis(5));

    public PlayerLoginListener(PlayerManager playerManager,
                               UUIDManager uuidManager,
                               LogManager logManager,
                               CosmeticManager cosmeticManager,
                               PunishmentManager punishmentManager,
                               StatisticsManager statisticsManager) {
        this.playerManager = playerManager;
        this.uuidManager = uuidManager;
        this.punishmentManager = punishmentManager;
        this.cosmeticManager = cosmeticManager;
        this.logManager = logManager;
        this.statisticsManager = statisticsManager;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        UUID uuid = event.getUniqueId();
        LoginData data;
        try {
            // Queued behind any writes from the last time they were online.
            data = this.playerManager.getDatabase().submit(() -> this.read(uuid)).get(LOGIN_SECONDS, TimeUnit.SECONDS);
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
                this.playerManager.loadOfflinePlayer(uuid),
                this.statisticsManager.getTimeStatistic(uuid),
                this.punishmentManager.load(uuid),
                this.cosmeticManager.loadActive(uuid));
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
        this.playerManager.getDatabase().call("load " + uuid, () -> this.read(uuid), loaded -> {
            if (Bukkit.getPlayer(uuid) != player || this.playerManager.getByUUID(uuid) != null) return;
            this.finishJoin(player, loaded);
        }, failure -> player.kickPlayer(LOAD_FAILED));
    }

    private void finishJoin(Player player, LoginData data) {
        UUID uuid = player.getUniqueId();
        String name = player.getName();
        // First, because it creates the row that a new player's other writes refer to.
        this.playerManager.getDatabase().write("record the name of " + uuid, () -> this.uuidManager.record(uuid, name));

        SlimePlayer playerData = this.playerManager.load(player, data);

        // resource pack!
        player.setResourcePack(ServerConstants.RESOURCE_PACK, ServerConstants.RESOURCE_PACK_HASH, "Please accept the resource pack.", true);
        this.playerManager.updateVisibility(playerData);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);

        Player player = event.getPlayer();
        // A second connection for this account may have read before the save made below.
        this.pendingLogins.discard(player.getUniqueId());
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) return;
        Events.call(new PlayerDataEvent(playerData, PlayerDataEvent.Status.QUIT_SERVER));
    }

    @EventHandler
    public void onStatusChange(PlayerDataEvent event) {
        PlayerDataEvent.Status status = event.getStatus();
        SlimePlayer playerData = event.getPlayerData();
        Player player = playerData.toBukkit();

        if (status == PlayerDataEvent.Status.JOIN_SERVER) {

            playerData.setScoreboard(new LobbyScoreboard());
            PlayerUtil.giveJoinItems(player);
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
            Events.call(new PlayerDataEvent(playerData, PlayerDataEvent.Status.JOIN_SERVER));
            return;
        }

        player.kickPlayer("Resource pack failed to load. Please try rejoining.");
    }

}
