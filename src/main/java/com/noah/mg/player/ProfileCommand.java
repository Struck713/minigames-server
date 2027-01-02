package com.noah.mg.player;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.game.kit.OwnedKitManager;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.item.ItemBuilder;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.profile.PlayerProfile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProfileCommand extends Command {

    private UUIDManager uuidManager;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    private OwnedKitManager ownedKitManager;
    private FriendManager friendManager;
    private PunishmentManager punishmentManager;
    private CosmeticManager cosmeticManager;
    private DatabaseExecutor database;

    public ProfileCommand(UUIDManager uuidManager, PlayerManager playerManager, StatisticsManager statisticsManager, OwnedKitManager ownedKitManager, FriendManager friendManager, PunishmentManager punishmentManager, CosmeticManager cosmeticManager, DatabaseExecutor database) {
        super("profile", SlimeRank.ADMIN.getPower(), Lang.important("Profile", "/profile <uuid|name>"));
        this.uuidManager = uuidManager;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
        this.ownedKitManager = ownedKitManager;
        this.friendManager = friendManager;
        this.punishmentManager = punishmentManager;
        this.cosmeticManager = cosmeticManager;
        this.database = database;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {
        if (args.length == 1) {

            String argument = args[0];
            if (UUIDManager.UUID_PATTERN.matcher(argument).matches()) {
                this.open(player, argument, UUID.fromString(argument));
                return CommandReturn.EXIT;
            }

            this.uuidManager.findUuid(argument).then(uuid -> {
                if (uuid == null) player.sendMessage(Lang.important("Profile", "Player with the name, %s, could not be found.", argument));
                else this.open(player, argument, uuid);
            }, () -> this.tellLoadFailed(player, argument));
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }

    private void open(SlimePlayer player, String argument, UUID uuid) {
        this.database.prepare("load the profile of " + uuid, () -> this.load(uuid)).then(found -> {
            if (found == null) player.sendMessage(Lang.important("Profile", "Player with the UUID, %s, could not be found.", uuid.toString()));
            else this.show(player, found);
        }, () -> this.tellLoadFailed(player, argument));
    }

    private void tellLoadFailed(SlimePlayer player, String argument) {
        player.sendMessage(Lang.important("Profile", "Could not load the profile of %s.", argument));
    }

    /** Everything /profile reads. Names of friends are looked up for all of them, as any may be offline. */
    private record Profile(UUID uuid, String name, SlimePlayer stored,
                           StatisticsManager.TimeStatistics timeStats,
                           List<Pair<String, StatisticsManager.GameStatistics>> games,
                           Map<String, List<String>> kits,
                           List<Punishment> warnings,
                           List<Cosmetic.Serialized> cosmetics,
                           Map<UUID, String> friends) { }

    /** Runs on the database thread. Returns {@code null} if the player has never joined. */
    private Profile load(UUID uuid) {
        String name = this.uuidManager.findName(uuid).now();
        if (name == null) return null;

        List<Pair<String, StatisticsManager.GameStatistics>> games = this.statisticsManager.findAllGameStatistics(uuid).now();
        Map<String, List<String>> kits = new HashMap<>();
        for (Pair<String, StatisticsManager.GameStatistics> game : games) {
            kits.put(game.getKey(), this.ownedKitManager.find(uuid, game.getKey()).now().owned());
        }

        // Also read for an online player, in case they leave before this is shown.
        SlimePlayer stored = this.playerManager.findStoredPlayer(uuid).now();
        return new Profile(uuid, name, stored, this.statisticsManager.findTimeStatistics(uuid).now(),
                games, kits, this.punishmentManager.find(uuid).now().getWarnings(),
                this.cosmeticManager.findOwned(uuid).now(),
                this.uuidManager.findNames(this.friendManager.find(uuid).now().getFriends()).now());
    }

    private void show(SlimePlayer player, Profile found) {
        if (!player.isOnline()) return;

        SlimePlayer target = this.playerManager.getByUUID(found.uuid());
        PlayerProfile profile;
        if (target != null) profile = target.toBukkit().getPlayerProfile();
        else {
            target = found.stored();
            profile = Bukkit.createPlayerProfile(found.uuid(), found.name());
        }

        Menu menu = new Menu(player, "Profile > " + profile.getName(), 27);
        menu.open();

        menu.addButton(11, PlayerHead.create(target, profile, found.timeStats()));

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
