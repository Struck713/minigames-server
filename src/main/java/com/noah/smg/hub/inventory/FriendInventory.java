package com.noah.smg.hub.inventory;

import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.game.Game;
import com.noah.smg.menu.Menu;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.friends.FriendData;
import com.noah.smg.player.friends.FriendManager;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.player.statistics.TimeStats;
import com.noah.smg.util.Lang;
import com.noah.smg.util.TimeUtil;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class FriendInventory extends Menu {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM-dd-yyyy hh:mm:ss a", ServerConstants.LOCALE);

    private static final ItemBuilder REMOVE = new ItemBuilder(Material.RED_DYE)
            .name(ChatColor.RED + "Remove")
            .flags(ItemFlag.HIDE_ENCHANTS)
            .lore(ChatColor.GRAY + "Click to view.");

    private static final ItemBuilder REQUESTS = new ItemBuilder(Material.BONE_MEAL)
            .name(ChatColor.WHITE + "Requests")
            .flags(ItemFlag.HIDE_ENCHANTS)
            .lore(ChatColor.GRAY + "Click to view.");

    private static final ItemBuilder FRIENDS = new ItemBuilder(Material.LIME_DYE)
            .name(ChatColor.WHITE + "Friends")
            .flags(ItemFlag.HIDE_ENCHANTS)
            .lore(ChatColor.GRAY + "Click a friend to teleport to them!");

    private static final ItemStack NO_FRIENDS = new ItemBuilder(Material.PAPER)
            .name(ChatColor.RED + "You don't have any friends!")
            .lore(ChatColor.GRAY + "Use " + ChatColor.WHITE + "/friend add" + ChatColor.GRAY + " to add some!")
            .build();

    private Hub plugin;
    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;

    private PlayerData playerData;
    private FriendData friendData;

    public FriendInventory(Hub plugin,
                           PlayerData playerData,
                           PlayerManager playerManager,
                           UUIDManager uuidManager,
                           FriendManager friendManager,
                           StatisticsManager statisticsManager) {
        super(playerData, "Friends", 36);
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.uuidManager = uuidManager;
        this.friendManager = friendManager;
        this.statisticsManager = statisticsManager;
        this.playerData = playerData;

        this.openFriends();
        this.open();
    }

    public void openFriends() {
        this.reset();
        this.runAsync(() -> {
            int index = 9;
            for (UUID friendUUID : friendData.getFriends()) {
                PlayerData friend = playerManager.getByUUID(friendUUID);
                TimeStats timeStats = statisticsManager.getTimeStatistic(friendUUID);

                PlayerProfile profile;
                long lastOnline = 0;
                if (friend == null) {
                    friend = playerManager.loadOfflinePlayer(friendUUID);
                    lastOnline = timeStats.getLast();
                    profile = uuidManager.getPlayerProfile(friendUUID);
                } else profile = friend.toBukkit().getPlayerProfile();

                ItemBuilder item = new ItemBuilder(Material.PLAYER_HEAD)
                        .headOptions(profile);

                boolean online = lastOnline == 0;
                Game game = friend.getGame();
                String gameLocation = ChatColor.BLUE + (game == null ? "In Hub" : "Playing " + game.getName());
                String displayName = friend.getRank().getDisplayName(profile.getName(), ChatColor.WHITE);
                String playTime = "   " + ChatColor.GRAY + TimeUtil.format(online ? timeStats.getCurrentOnline() : timeStats.getOnline(), ", \n   " + ChatColor.GRAY);
                String status = online ? ChatColor.GREEN + "NOW" : ChatColor.GRAY + DATE_FORMAT.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(lastOnline), ServerConstants.TIME_ZONE));

                LevelData levelData = friend.getLevels();
                final PlayerData finalFriend = friend;
                FriendInventory.this.addButton(index++,
                        item.name(displayName)
                                .lore(
                                        lastOnline == 0 ? gameLocation : ChatColor.RED + "Offline",
                                        " ",
                                        ChatColor.WHITE + "Coins: " + ServerConstants.PRIMARY_COLOR + friend.getCoins(),
                                        ChatColor.WHITE + "Level: " + ServerConstants.PRIMARY_COLOR + levelData.getLevel(),
                                        ChatColor.WHITE + "Experience: " + ServerConstants.PRIMARY_COLOR + levelData.getExp(),
                                        " ",
                                        ChatColor.WHITE + "Last Online: " + status,
                                        ChatColor.WHITE + "Time Played:",
                                        ChatColor.GRAY + playTime
                                ).build(),
                        type -> {
                            if (online) {
                                playerManager.transport(playerData, finalFriend);
                                return;
                            }
                            playerData.sendMessage(Lang.get("Friends", "%s is not online!", displayName));
                        }
                );
            }
        });
    }

    public void openRemove() {
        this.reset();
        this.runAsync(() -> {
            int index = 9;
            for (UUID request : this.friendData.getFriends()) {
                String name = this.uuidManager.getName(request);
                this.addButton(
                        index,
                        new ItemBuilder(Material.PLAYER_HEAD)
                                .name(ServerConstants.PRIMARY_COLOR + name)
                                .headOptions(uuidManager.getPlayerProfile(request))
                                .lore(ChatColor.WHITE + "Shift-right" + ChatColor.RED + " click to remove.")
                                .build(),
                        type -> {
                            if (type != ClickType.SHIFT_RIGHT) return;
                            this.friendManager.removeFriend(this.playerData, request, name);
                        });
                index++;
            }
        });

    }

    public void openRequests() {
        this.reset();
        this.runAsync(() -> {
            int index = 9;
            for (UUID request : this.friendData.getRequests()) {
                String name = this.uuidManager.getName(request);
                this.addButton(
                        index,
                        new ItemBuilder(Material.PLAYER_HEAD)
                                .name(ServerConstants.PRIMARY_COLOR + name)
                                .lore(ChatColor.WHITE + "Left click" + ChatColor.GRAY + " to accept.",
                                        ChatColor.WHITE + "Shift-right click" + ChatColor.GRAY + " to deny.")
                                .headOptions(this.uuidManager.getPlayerProfile(request))
                                .build(),
                        type -> {
                            if (type == ClickType.SHIFT_RIGHT) return;
                            this.friendManager.acceptFriendRequest(this.playerData, request, name);
                        });
                index++;
            }
        });
    }

    private void runAsync(Runnable runnable) {
        new BukkitRunnable() {

            @Override
            public void run() {
                runnable.run();
            }
        }.runTaskAsynchronously(this.plugin);
    }

    @Override
    public void reset() {
        super.reset();
        this.friendData = this.friendManager.load(this.playerData);
        this.addButton(3, REQUESTS.build(), type -> this.openRequests());
        this.addButton(4, FRIENDS.build(), type -> this.openFriends());
        this.addButton(5, REMOVE.build(), type -> this.openRemove());
    }

}
