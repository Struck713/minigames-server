package com.noah.mg.listeners;

import java.util.Date;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

import com.noah.mg.ServerConstants;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameItems;
import com.noah.mg.listeners.events.PlayerDataEvent;
import com.noah.mg.player.PlayerManager;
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

    public PlayerLoginListener(PlayerManager playerManager,
                               UUIDManager uuidManager,
                               LogManager logManager,
                               CosmeticManager cosmeticManager,
                               PunishmentManager punishmentManager) {
        this.playerManager = playerManager;
        this.uuidManager = uuidManager;
        this.punishmentManager = punishmentManager;
        this.cosmeticManager = cosmeticManager;
        this.logManager = logManager;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        UUID uuid = event.getUniqueId();
        PunishmentData playerPunishmentData = this.punishmentManager.load(uuid);

        // we do this to allow any player to log in, no matter the player count!
        if (!playerPunishmentData.isBanned()) {
            event.setLoginResult(AsyncPlayerPreLoginEvent.Result.ALLOWED);
            return;
        }

        Punishment punishment = playerPunishmentData.getBan();
        event.setKickMessage(punishment.toString());
        event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_OTHER);
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        event.setJoinMessage(null);

        final Player player = event.getPlayer();
        final UUID uuid = player.getUniqueId();

        final Location spawn = ServerConstants.getSpawnLocation();
        player.teleport(spawn);

        this.uuidManager.record(uuid, player.getName());

        SlimePlayer playerData = this.playerManager.load(player);
        PunishmentData punishmentData = this.punishmentManager.load(playerData);
        if (punishmentData.isMuted()) playerData.setMuted(true);

        // resource pack!
        player.setResourcePack(ServerConstants.RESOURCE_PACK, ServerConstants.RESOURCE_PACK_HASH, "Please accept the resource pack.", true);
        this.playerManager.updateVisibility(playerData);
        PlayerUtil.reset(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);

        Player player = event.getPlayer();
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

            for (Cosmetic.Serialized serialized : this.cosmeticManager.loadActive(playerData)) {
                Cosmetic cosmetic = this.cosmeticManager.getCosmetic(serialized.getType(), serialized.getName());
                if (cosmetic == null) continue;
                playerData.setActiveCosmetic(cosmetic);
            }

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

            this.cosmeticManager.saveActive(playerData, playerData.getActiveCosmetics());

            this.playerManager.save(playerData);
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
            Events.call(new PlayerDataEvent(playerData, PlayerDataEvent.Status.JOIN_SERVER));
            return;
        }

        player.kickPlayer("Resource pack failed to load. Please try rejoining.");
    }

}
