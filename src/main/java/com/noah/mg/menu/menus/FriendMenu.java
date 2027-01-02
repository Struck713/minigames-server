package com.noah.mg.menu.menus;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.menu.Menu;
import com.noah.mg.menu.MenuPage;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.friends.FriendData;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.StatisticsManager;
import com.noah.mg.util.AsyncUtil;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.profile.PlayerProfile;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class FriendMenu extends Menu {

    private static final int FIRST_ENTRY_SLOT = 9;
    private static final int ENTRIES_PER_PAGE = 27;
    private static final int PREVIOUS_PAGE_SLOT = 0;
    private static final int NEXT_PAGE_SLOT = 8;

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

    private static final ItemBuilder PREVIOUS_PAGE = new ItemBuilder(Material.ARROW)
            .name(ChatColor.WHITE + "Previous page");

    private static final ItemBuilder NEXT_PAGE = new ItemBuilder(Material.ARROW)
            .name(ChatColor.WHITE + "Next page");

    private Hub plugin;
    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;

    private SlimePlayer playerData;
    /** Goes up whenever the menu is redrawn, so that a slow load cannot draw over a newer one. */
    private int drawing;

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
        this.openFriends(0);
    }

    public void openRemove() {
        this.openRemove(0);
    }

    public void openRequests() {
        this.openRequests(0);
    }

    private void openFriends(int pageNumber) {
        // Copied here because the player list must only be read on the main thread.
        Map<UUID, SlimePlayer> online = this.playerManager.getPlayers().stream()
                .collect(Collectors.toMap(SlimePlayer::getUUID, Function.identity()));

        this.showPage(pageNumber, this::openFriends,
                friendData -> friendData.getFriends().stream()
                        .sorted(Comparator.<UUID>comparingInt(uuid -> online.containsKey(uuid)
                                        ? online.get(uuid).getRank().getPower()
                                        : Integer.MAX_VALUE)
                                .thenComparing(Comparator.naturalOrder()))
                        .toList(),
                uuid -> new Friend(
                        uuid,
                        this.uuidManager.getName(uuid),
                        online.containsKey(uuid) ? online.get(uuid) : this.playerManager.loadOfflinePlayer(uuid),
                        this.statisticsManager.getTimeStatistic(uuid)),
                this::addFriendButton);
    }

    private void openRemove(int pageNumber) {
        this.showPage(pageNumber, this::openRemove,
                friendData -> friendData.getFriends().stream().sorted().toList(),
                uuid -> new Named(uuid, this.uuidManager.getName(uuid)),
                (slot, friend) -> this.addButton(
                        slot,
                        new ItemBuilder(Material.PLAYER_HEAD)
                                .name(ServerConstants.PRIMARY_COLOR + friend.name())
                                .headOptions(profile(friend.uuid(), friend.name()))
                                .lore(ChatColor.WHITE + "Shift-right" + ChatColor.RED + " click to remove.")
                                .build(),
                        type -> {
                            if (type != ClickType.SHIFT_RIGHT) return;
                            this.friendManager.removeFriend(this.playerData, friend.uuid(), friend.name());
                            this.close();
                        }));
    }

    private void openRequests(int pageNumber) {
        this.showPage(pageNumber, this::openRequests,
                friendData -> friendData.getRequests().stream().sorted().toList(),
                uuid -> new Named(uuid, this.uuidManager.getName(uuid)),
                (slot, request) -> this.addButton(
                        slot,
                        new ItemBuilder(Material.PLAYER_HEAD)
                                .name(ServerConstants.PRIMARY_COLOR + request.name())
                                .lore(ChatColor.WHITE + "Left click" + ChatColor.GRAY + " to accept.",
                                        ChatColor.WHITE + "Shift-right click" + ChatColor.GRAY + " to deny.")
                                .headOptions(profile(request.uuid(), request.name()))
                                .build(),
                        type -> {
                            if (type == ClickType.SHIFT_RIGHT) this.deny(request);
                            else this.friendManager.acceptFriendRequest(this.playerData, request.uuid(), request.name());
                            this.close();
                        }));
    }

    private void deny(Named request) {
        SlimePlayer viewer = this.playerData;
        AsyncUtil.runAsync(this.plugin,
                () -> {
                    this.friendManager.denyFriendRequest(viewer, request.uuid());
                    return request.name();
                },
                name -> viewer.sendMessage(Lang.get("Friends", "You denied the friend request from %s.", name)));
    }

    /**
     * Draws one page of a tab.
     *
     * @param listed the tab's players in display order, run off the main thread
     * @param load what one entry needs from the database, run off the main thread
     * @param addEntry draws one entry in a slot, run on the main thread
     */
    private <T> void showPage(int pageNumber,
                              IntConsumer openPage,
                              Function<FriendData, List<UUID>> listed,
                              Function<UUID, T> load,
                              BiConsumer<Integer, T> addEntry) {
        this.reset();
        this.addButton(FIRST_ENTRY_SLOT, LOADING);

        int requested = this.drawing;
        AsyncUtil.runAsync(this.plugin,
                () -> {
                    List<UUID> uuids = listed.apply(this.friendManager.load(this.playerData));
                    MenuPage page = MenuPage.of(uuids.size(), ENTRIES_PER_PAGE, pageNumber);
                    return new LoadedPage<>(page, uuids.subList(page.from(), page.to()).stream().map(load).toList());
                },
                loaded -> {
                    if (this.isDestroyed() || requested != this.drawing) return;

                    this.reset();
                    MenuPage page = loaded.page();
                    if (page.hasPrevious()) this.addButton(PREVIOUS_PAGE_SLOT, PREVIOUS_PAGE.build(), type -> openPage.accept(page.number() - 1));
                    if (page.hasNext()) this.addButton(NEXT_PAGE_SLOT, NEXT_PAGE.build(), type -> openPage.accept(page.number() + 1));
                    IntStream.range(0, loaded.entries().size())
                            .forEach(index -> addEntry.accept(FIRST_ENTRY_SLOT + index, loaded.entries().get(index)));
                });
    }

    private void addFriendButton(int slot, Friend friend) {
        SlimePlayer player = friend.player();
        PlayerProfile profile = player.isOnline()
                ? player.toBukkit().getPlayerProfile()
                : profile(friend.uuid(), friend.name());

        this.addButton(slot,
                ItemUtil.createHead(player, profile, friend.timeStatistics()),
                type -> {
                    if (!player.isOnline()) {
                        this.playerData.sendMessage(Lang.wrong("Friend", "%s is not online!", friend.name()));
                        return;
                    }
                    this.playerManager.transport(this.playerData, player);
                    this.close();
                });
    }

    private static PlayerProfile profile(UUID uuid, String name) {
        return Bukkit.createPlayerProfile(uuid, name);
    }

    @Override
    public void reset() {
        super.reset();
        this.drawing++;

        this.addButton(3, REQUESTS.build(), type -> this.openRequests());
        this.addButton(4, FRIENDS.build(), type -> this.openFriends());
        this.addButton(5, REMOVE.build(), type -> this.openRemove());
    }

    private record LoadedPage<T>(MenuPage page, List<T> entries) { }

    private record Named(UUID uuid, String name) { }

    private record Friend(UUID uuid, String name, SlimePlayer player, StatisticsManager.TimeStatistics timeStatistics) { }

}
