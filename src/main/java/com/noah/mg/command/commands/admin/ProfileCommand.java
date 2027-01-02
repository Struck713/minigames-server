package com.noah.mg.command.commands.admin;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.KitManager;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.player.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.profile.PlayerProfile;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProfileCommand extends Command {

    private UUIDManager uuidManager;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    private KitManager playerKitManager;
    private FriendManager friendManager;
    private PunishmentManager punishmentManager;
    private CosmeticManager cosmeticManager;

    public ProfileCommand(UUIDManager uuidManager, PlayerManager playerManager, StatisticsManager statisticsManager, KitManager playerKitManager, FriendManager friendManager, PunishmentManager punishmentManager, CosmeticManager cosmeticManager) {
        super("profile", SlimeRank.ADMIN.getPower(), Lang.important("Profile", "/profile <uuid|name>"));
        this.uuidManager = uuidManager;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
        this.playerKitManager = playerKitManager;
        this.friendManager = friendManager;
        this.punishmentManager = punishmentManager;
        this.cosmeticManager = cosmeticManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        if (args.length == 1) {

            String argument = args[0];
            boolean byUuid = UUIDManager.UUID_PATTERN.matcher(argument).matches();
            // Looked up now: the online players are only read on the main thread.
            SlimePlayer online = byUuid ? this.playerManager.getByUUID(UUID.fromString(argument))
                    : this.playerManager.getByName(argument);

            this.playerManager.getDatabase().call("load the profile of " + argument,
                    () -> this.load(argument, byUuid, online),
                    profile -> this.show(player, argument, profile),
                    failure -> player.sendMessage(Lang.important("Profile", "Could not load the profile of %s.", argument)));
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }

    /** Everything /profile reads. Names of friends are looked up for all of them, as any may be offline. */
    private record Profile(UUID uuid, String name, SlimePlayer stored,
                           StatisticsManager.TimeStatistics timeStats,
                           List<Pair<String, StatisticsManager.GameStatistics>> games,
                           Map<String, List<String>> kits,
                           List<Punishment> warnings,
                           List<Cosmetic.Serialized> cosmetics,
                           Map<UUID, String> friends) { }

    /** Runs on the database thread. */
    private Profile load(String argument, boolean byUuid, SlimePlayer online) {
        UUID uuid;
        if (online != null) uuid = online.getUUID();
        else uuid = byUuid ? UUID.fromString(argument) : this.uuidManager.getUUID(argument);
        String name = uuid == null ? null : this.uuidManager.getName(uuid);
        if (name == null) return new Profile(uuid, null, null, null, null, null, null, null, null);

        List<Pair<String, StatisticsManager.GameStatistics>> games = this.statisticsManager.getAllGameStatistics(uuid);
        // Also read for an online player, in case they leave before this is shown.
        SlimePlayer target = this.playerManager.loadOfflinePlayer(uuid);
        Map<String, List<String>> kits = new HashMap<>();
        for (Pair<String, StatisticsManager.GameStatistics> game : games) {
            kits.put(game.getKey(), this.playerKitManager.load(target, game.getKey()).getValue());
        }

        Map<UUID, String> friends = new LinkedHashMap<>();
        for (UUID friend : this.friendManager.load(target).getFriends()) friends.put(friend, this.uuidManager.getName(friend));

        return new Profile(uuid, name, target, this.statisticsManager.getTimeStatistic(uuid),
                games, kits, this.punishmentManager.load(uuid).getWarnings(),
                this.cosmeticManager.loadAll(uuid), friends);
    }

    private void show(SlimePlayer player, String argument, Profile found) {
        if (!player.isOnline()) return;
        if (found.uuid() == null) {
            player.sendMessage(Lang.important("Profile", "Player with the name, %s, could not be found.", argument));
            return;
        }
        if (found.name() == null) {
            player.sendMessage(Lang.important("Profile", "Player with the UUID, %s, could not be found.", found.uuid().toString()));
            return;
        }

        SlimePlayer target = this.playerManager.getByUUID(found.uuid());
        PlayerProfile profile;
        if (target != null) profile = target.toBukkit().getPlayerProfile();
        else {
            target = found.stored();
            profile = Bukkit.createPlayerProfile(found.uuid(), found.name());
        }

        Menu menu = new Menu(player, "Profile > " + profile.getName(), 27);
        menu.open();

        menu.addButton(11, ItemUtil.createHead(target, profile, found.timeStats()));

        this.addGameStatistics(menu, found);
        this.addWarningsButton(menu, found.warnings());
        this.addCosmeticsButton(menu, found.cosmetics());
        this.addFriendsButton(menu, found.friends());
    }

    private void addGameStatistics(Menu menu, Profile profile) {
        StringBuilder list = new StringBuilder();
        for (Pair<String, StatisticsManager.GameStatistics> gameStat : profile.games()) {
            StatisticsManager.GameStatistics stats = gameStat.getValue();
            List<String> kits = profile.kits().get(gameStat.getKey());
            list.append(ChatColor.WHITE + gameStat.getKey() + ":\n");
            list.append(ChatColor.WHITE + " - " + ChatColor.GRAY + "Games Played: " + ChatColor.WHITE + stats.getPlayed() + "\n");
            list.append(ChatColor.WHITE + " - " + ChatColor.GRAY + "Wins: " + ChatColor.WHITE + stats.getWon() + ChatColor.GRAY + " (" + Lang.NUMBER_FORMAT.format(stats.getWinPercentage()) + "%)\n");
            list.append(ChatColor.WHITE + " - " + ChatColor.GRAY + "Losses: " + ChatColor.WHITE + stats.getLosses() + ChatColor.GRAY + " (" + Lang.NUMBER_FORMAT.format(stats.getLosePercentage()) + "%)\n");
            list.append(ChatColor.WHITE + " - " + ChatColor.GRAY + "Kits: " + ChatColor.WHITE + Lang.list(kits) + "\n");
            list.append("\n");
        }

        menu.addButton(12, new ItemBuilder(Material.MINECART)
                .name(ServerConstants.PRIMARY_COLOR + "Game Statistics")
                .lore(list.substring(0, list.length() - 1))
                .build()
        );
    }

    private void addWarningsButton(Menu menu, List<Punishment> punishments) {
        StringBuilder list = new StringBuilder();
        for (Punishment punishment : punishments) {
            list.append(ChatColor.WHITE + TimeUtil.format(punishment.getIssued()) + ChatColor.GRAY + ":\n");
            list.append(ChatColor.GRAY + " - " + ChatColor.GRAY + "Issuer: " + ChatColor.WHITE + punishment.getIssuerName() + "\n");
            list.append(ChatColor.GRAY + " - " + ChatColor.GRAY + "Reason: " + ChatColor.WHITE + punishment.getReason() + "\n");
            list.append(ChatColor.GRAY + " - " + ChatColor.GRAY + "Expires: " + ChatColor.RED + "NEVER" + "\n");
            list.append("\n");
        }
        menu.addButton(13, new ItemBuilder(Material.BARRIER)
                .name(ServerConstants.PRIMARY_COLOR + "Warnings")
                .lore(ChatColor.WHITE + (list.length() == 0 ? "This player has no punishments." : list.toString()))
                .build()
        );
    }

    public void addCosmeticsButton(Menu menu, List<Cosmetic.Serialized> cosmetics) {
        String owned = cosmetics.stream()
                .filter(stored -> this.cosmeticManager.getCosmetic(stored.getType(), stored.getName()) != null)
                .map(Cosmetic.Serialized::getName)
                .collect(Collectors.joining(", "));
        menu.addButton(14, new ItemBuilder(Material.CHEST)
                .name(ServerConstants.PRIMARY_COLOR + "Cosmetics")
                .lore(ChatColor.WHITE + (owned.isEmpty() ? "This player has no cosmetics." : Lang.separate(owned, 40, "\n" + ChatColor.WHITE)))
                .build()
        );
    }

    private void addFriendsButton(Menu menu, Map<UUID, String> friends) {
        StringBuilder list = new StringBuilder();
        friends.forEach((friend, name) -> {
            SlimePlayer friendData = this.playerManager.getByUUID(friend);
            if (friendData != null) list.append(ChatColor.GREEN + " ■ " + ChatColor.WHITE + friendData.getName() + ChatColor.GRAY + " : " + ChatColor.WHITE + friend + "\n");
            else list.append(ChatColor.RED + " ■ " + ChatColor.WHITE + name + ChatColor.GRAY + " : " + ChatColor.WHITE + friend + "\n");
        });

        menu.addButton(15, new ItemBuilder(Material.BOOK)
                .name(ServerConstants.PRIMARY_COLOR + "Friends")
                .lore(ChatColor.WHITE + (list.length() == 0 ? "This player has no friends." : list.toString()))
                .build()
        );
    }

}
