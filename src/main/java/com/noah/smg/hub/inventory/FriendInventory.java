package com.noah.smg.hub.inventory;

import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.game.Game;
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
import com.noah.smg.util.player.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.profile.PlayerProfile;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

public class FriendInventory implements Listener {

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

    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;

    private PlayerData playerData;
    private FriendData friendData;
    private int current;
    private Inventory inventory;

    public FriendInventory(Hub hub,
                           PlayerData playerData,
                           PlayerManager playerManager,
                           UUIDManager uuidManager,
                           FriendManager friendManager,
                           StatisticsManager statisticsManager) {
        this.playerManager = playerManager;
        this.uuidManager = uuidManager;
        this.friendManager = friendManager;
        this.statisticsManager = statisticsManager;
        this.playerData = playerData;
        this.inventory = Bukkit.createInventory(null, 36, "Friends");
        this.current = 0;
        hub.registerEvents(this);

        this.friendData = friendManager.load(playerData);
        this.playerData.toBukkit().openInventory(this.inventory);

        this.openFriends();
    }

    public void openFriends() {
        this.current = 0;
        this.reset();

        int index = 9;
        for (UUID friendUUID : this.friendData.getFriends()) {
            PlayerData friend = this.playerManager.getByUUID(friendUUID);
            TimeStats timeStats = this.statisticsManager.getTimeStatistic(friendUUID);

            PlayerProfile profile;
            long lastOnline = 0;
            if (friend == null) {
                friend = this.playerManager.loadOfflinePlayer(friendUUID);
                lastOnline = timeStats.getLast();
                profile = this.uuidManager.getPlayerProfile(friendUUID);
            } else profile = friend.toBukkit().getPlayerProfile();

            ItemBuilder item = new ItemBuilder(Material.PLAYER_HEAD)
                    .headOptions(profile);

            Game game = friend.getGame();
            String gameLocation = ChatColor.BLUE + (game == null ?  "In Hub" : "Playing " + game.getName());
            String displayName = friend.getRank().getDisplayName(profile.getName(), ChatColor.WHITE);
            String playTime = "   " + ChatColor.GRAY + TimeUtil.format(lastOnline == 0 ? timeStats.getCurrentOnline() : timeStats.getOnline(), ", \n   " + ChatColor.GRAY);
            String status = lastOnline == 0 ? ChatColor.GREEN + "NOW" : ChatColor.GRAY + DATE_FORMAT.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(lastOnline), ServerConstants.TIME_ZONE));

            LevelData levelData = friend.getLevels();
            this.inventory.setItem(index,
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
                            ).build()
            );
            index++;
        }

        if (index == 9) this.inventory.setItem(22, NO_FRIENDS);
    }

    public void openRemove() {
        this.current = 1;
        this.reset();

        int index = 9;
        for (UUID request : this.friendData.getFriends()) {
            String name = this.uuidManager.getName(request);
            this.inventory.setItem(index, new ItemBuilder(Material.PLAYER_HEAD)
                    .name(ServerConstants.PRIMARY_COLOR + name)
                    .headOptions(uuidManager.getPlayerProfile(request))
                    .lore(ChatColor.WHITE + "Shift-right" + ChatColor.RED + " click to remove.")
                    .build());
            index++;
        }

    }

    public void openRequests() {
        this.current = 2;
        this.reset();

        int index = 9;
        for (UUID request : this.friendData.getRequests()) {
            String name = this.uuidManager.getName(request);
            this.inventory.setItem(index, new ItemBuilder(Material.PLAYER_HEAD)
                    .name(ServerConstants.PRIMARY_COLOR + name)
                    .lore(ChatColor.WHITE + "Left click" + ChatColor.GRAY + " to accept.",
                            ChatColor.WHITE + "Shift-right click" + ChatColor.GRAY + " to deny.")
                    .headOptions(this.uuidManager.getPlayerProfile(request))
                    .build());
            index++;
        }

    }

    public void reset() {
        this.inventory.clear();
        this.inventory.setItem(3, REQUESTS.build());
        this.inventory.setItem(4, FRIENDS.build());
        this.inventory.setItem(5, REMOVE.build());
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        if (inventory.equals(this.inventory)) {
            event.setCancelled(true);

            ClickType type = event.getClick();
            ItemStack clicked = event.getCurrentItem();
            String itemName = ItemUtil.getName(clicked);
            if (itemName == null) return;
            if (this.friendData == null) return;

            if (itemName.equalsIgnoreCase("Friends")  && this.current != 0) this.openFriends();
            if (itemName.equalsIgnoreCase("Remove") && this.current != 1) this.openRemove();
            if (itemName.equalsIgnoreCase("Requests")  && this.current != 2) this.openRequests();

            // main menu
            if (this.current == 0) {
                int index = event.getSlot() - 9; // index
                if (index < 0) return;

                UUID uuid = this.friendData.getFriends().get(index);
                PlayerData target = this.playerManager.getByUUID(uuid);
                if (target == null) return;

                PlayerUtil.transport(this.playerData, target);
                return;
            }

            // remove
            if (this.current == 1) {
                if (type != ClickType.SHIFT_RIGHT) return;
                int index = event.getSlot() - 9; // index
                if (index < 0) return;

                UUID uuid = this.friendData.getFriends().get(index);
                this.friendManager.removeFriend(this.playerData, uuid, itemName);
                this.friendData = this.friendManager.load(this.playerData);
                this.reset();
                return;
            }

            // requests
            if (this.current == 2) {
                int index = event.getSlot() - 9; // index
                if (index < 0) return;

                if (type == ClickType.SHIFT_RIGHT) {
                    // deny
                    return;
                }

                UUID uuid = this.friendData.getRequests().get(index);
                this.friendManager.acceptFriendRequest(this.playerData, uuid, itemName);
                this.friendData = this.friendManager.load(this.playerData);
                this.reset();
            }

        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) { //destroy on close
        final Inventory inventory = event.getInventory();
        if (!inventory.equals(this.inventory)) return;

        this.inventory = null;
        this.playerData = null;
        this.friendData = null;
        this.uuidManager = null;
        HandlerList.unregisterAll(this);
    }

}
