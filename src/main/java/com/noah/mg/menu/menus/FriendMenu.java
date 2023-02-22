package com.noah.mg.menu.menus;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.friends.FriendData;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.player.statistics.TimeStats;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class FriendMenu extends Menu {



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

    private Hub plugin;
    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;

    private PlayerData playerData;
    private FriendData friendData;

    public FriendMenu(Hub plugin,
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
            Map<PlayerData, ItemStack> loadedFriends = new HashMap<>();
            friendData.getFriends().forEach(friendUUID -> {
                PlayerData friend = playerManager.getByUUID(friendUUID);
                TimeStats timeStats = statisticsManager.getTimeStatistic(friendUUID);

                PlayerProfile profile;
                if (friend == null) {
                    friend = playerManager.loadOfflinePlayer(friendUUID);
                    profile = uuidManager.getPlayerProfile(friendUUID);
                } else profile = friend.toBukkit().getPlayerProfile();

                final PlayerData finalFriend = friend;
                loadedFriends.put(finalFriend, ItemUtil.createHead(friend, profile, timeStats));
            });

            AtomicInteger index = new AtomicInteger(9);
            loadedFriends.entrySet()
                    .stream()
                    .sorted(Comparator.comparingInt(o -> (o.getKey().isOnline() ? 0 : 1)))
                    .forEachOrdered(entry -> {
                        FriendMenu.this.addButton(index.getAndIncrement(),
                            entry.getValue(),
                            type -> {
                                PlayerData friend = entry.getKey();
                                if (friend.isOnline()) {
                                    playerManager.transport(playerData, friend);
                                    FriendMenu.this.close();
                                    return;
                                }
                                playerData.sendMessage(Lang.get("Friends", "%s is not online!", friend.getName()));
                            }
                        );
                    });
            loadedFriends.clear();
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
                            this.close();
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
