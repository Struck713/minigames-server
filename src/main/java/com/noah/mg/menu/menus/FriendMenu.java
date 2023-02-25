package com.noah.mg.menu.menus;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.friends.FriendData;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.player.statistics.TimeStats;
import com.noah.mg.util.AsyncUtil;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.profile.PlayerProfile;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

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

    private static final ItemStack LOADING = new ItemBuilder(Material.PLAYER_HEAD)
            .name(ChatColor.WHITE + "Loading...")
            .build();

    private Hub plugin;
    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;

    private SlimePlayer playerData;
    private FriendData friendData;

    public FriendMenu(Hub plugin,
                      SlimePlayer playerData,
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
        this.showLoader();

        AsyncUtil.runAsync(this.plugin, () -> {
            List<UUID> allFriends = friendData.getFriends();
            List<SlimePlayer> context = allFriends.stream()
                    .map(uuid -> playerManager.getByUUID(uuid))
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparingInt(o -> o.getRank().getPower()))
                    .toList();

            int index = 9;
            for (SlimePlayer player : context) {
                TimeStats timeStats = statisticsManager.getTimeStatistic(player);
                PlayerProfile profile = player.toBukkit().getPlayerProfile();
                this.addButton(index, ItemUtil.createHead(player, profile, timeStats),
                        type -> {
                        if (player != null) {
                            playerManager.transport(playerData, player);
                            FriendMenu.this.close();
                        }
                });
                allFriends.remove(player.getUUID());
                index++;
            }

            for (UUID friendUUID : allFriends) {
                SlimePlayer offline = this.playerManager.loadOfflinePlayer(friendUUID);
                PlayerProfile profile = this.uuidManager.getPlayerProfile(friendUUID);
                TimeStats timeStats = statisticsManager.getTimeStatistic(friendUUID);
                this.addButton(index,
                        ItemUtil.createHead(offline, profile, timeStats),
                        type -> playerData.sendMessage(Lang.wrong("Friend", "%s is not online!", profile.getName()))
                );
                index++;
            }

        });
    }

    public void openRemove() {
        this.reset();
        this.showLoader();

        AsyncUtil.runAsync(this.plugin, () -> {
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
                            this.close();
                        });
                index++;
            }
        });

    }

    public void openRequests() {
        this.reset();

        AsyncUtil.runAsync(this.plugin, () -> {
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

    @Override
    public void reset() {
        super.reset();

        this.friendData = this.friendManager.load(this.playerData);
        this.addButton(3, REQUESTS.build(), type -> this.openRequests());
        this.addButton(4, FRIENDS.build(), type -> this.openFriends());
        this.addButton(5, REMOVE.build(), type -> this.openRemove());
    }

    public void showLoader() {
        for (int index = 0; index < this.friendData.getFriends().size(); index++) this.addButton(index + 9, LOADING);
    }

}
