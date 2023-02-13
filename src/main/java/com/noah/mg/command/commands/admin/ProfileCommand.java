package com.noah.mg.command.commands.admin;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.player.friends.FriendData;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.punish.PlayerPunishmentData;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentManager;
import com.noah.mg.player.statistics.GameStats;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.player.statistics.TimeStats;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.profile.PlayerProfile;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ProfileCommand extends Command {

    private UUIDManager uuidManager;
    private PlayerManager playerManager;
    private StatisticsManager statisticsManager;
    private FriendManager friendManager;
    private PunishmentManager punishmentManager;

    public ProfileCommand(UUIDManager uuidManager, PlayerManager playerManager, StatisticsManager statisticsManager, FriendManager friendManager, PunishmentManager punishmentManager) {
        super("profile", Ranks.ADMIN.getPower(), Lang.important("Profile", "/profile <uuid|name>"));
        this.uuidManager = uuidManager;
        this.playerManager = playerManager;
        this.statisticsManager = statisticsManager;
        this.friendManager = friendManager;
        this.punishmentManager = punishmentManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {
        if (args.length == 1) {

            String name = args[0];
            UUID uuid;
            if (!UUIDManager.UUID_PATTERN.matcher(name).matches()) uuid = uuidManager.getUUID(name);
            else {
                uuid = UUID.fromString(name);
                name = uuidManager.getName(uuid);
            }

            if (uuid == null) {
                player.sendMessage(Lang.important("Profile", "Player with the name, %s, could not be found.", name));
                return CommandReturn.EXIT;
            }

            if (name == null) {
                player.sendMessage(Lang.important("Profile", "Player with the UUID, %s, could not be found.", uuid.toString()));
                return CommandReturn.EXIT;
            }

            PlayerData target = this.playerManager.getByUUID(uuid);
            TimeStats timeStats = statisticsManager.getTimeStatistic(uuid);

            PlayerProfile profile;
            if (target == null) {
                target = playerManager.loadOfflinePlayer(uuid);
                profile = uuidManager.getPlayerProfile(uuid);
            } else profile = target.toBukkit().getPlayerProfile();

            Menu menu = new Menu(player, "Profile > " + profile.getName(), 27);
            menu.open();

            menu.addButton(11, ItemUtil.createHead(target, profile, timeStats));

            this.addGameStatistics(menu, target);
            this.addPunishmentButton(menu, target);
            this.addCosmeticsButton(menu);
            this.addFriendsButton(menu, target);

            //player.sendMessage(Lang.important("Seen",  "%s is %s.", target.getName(), "online"));
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }

    public void addGameStatistics(Menu menu, PlayerData target) {
        List<Pair<String, GameStats>> gameStats = this.statisticsManager.getAllGameStatistics(target);
        StringBuilder list = new StringBuilder();
        for (Pair<String, GameStats> gameStat : gameStats) {
            GameStats stats = gameStat.getValue();
            List<String> kits = stats.getKits();
            list.append(ChatColor.WHITE + gameStat.getKey() + ":\n");
            list.append(ChatColor.WHITE + " - " + ChatColor.GRAY + "Games Played: " + ChatColor.WHITE + stats.getPlayed() + "\n");
            list.append(ChatColor.WHITE + " - " + ChatColor.GRAY + "Wins: " + ChatColor.WHITE + stats.getWon() + ChatColor.GRAY + " (" + Lang.NUMBER_FORMAT.format(stats.getWinPercentage()) + "%)\n");
            list.append(ChatColor.WHITE + " - " + ChatColor.GRAY + "Losses: " + ChatColor.WHITE + stats.getLosses() + ChatColor.GRAY + " (" + Lang.NUMBER_FORMAT.format(stats.getLosePercentage()) + "%)\n");
            list.append(ChatColor.WHITE + " - " + ChatColor.GRAY + "Kits: " + ChatColor.WHITE + (kits == null || kits.isEmpty() ? "None" : StringUtils.join(kits, ", ")) + "\n");
            list.append("\n");
        }

        menu.addButton(12, new ItemBuilder(Material.MINECART)
                .name(ServerConstants.PRIMARY_COLOR + "Game Statistics")
                .lore(list.substring(0, list.length() - 1))
                .build()
        );
    }

    public void addPunishmentButton(Menu menu, PlayerData target) {
        PlayerPunishmentData punishmentData = this.punishmentManager.load(target);
        List<Punishment> punishments = punishmentData.getPunishments();
        StringBuilder list = new StringBuilder();
        for (Punishment punishment : punishments) {
            list.append(ChatColor.WHITE + TimeUtil.format(punishment.getIssued()) + ChatColor.GRAY + ":\n");
            list.append(ChatColor.GRAY + " - " + ChatColor.GRAY + "Type: " + ChatColor.WHITE + punishment.getPunishmentType().getName() + "\n");
            list.append(ChatColor.GRAY + " - " + ChatColor.GRAY + "Issuer: " + ChatColor.WHITE + punishment.getIssuerName() + "\n");
            list.append(ChatColor.GRAY + " - " + ChatColor.GRAY + "Reason: " + ChatColor.WHITE + punishment.getReason() + "\n");
            list.append(ChatColor.GRAY + " - " + ChatColor.GRAY + "Expires: " + ChatColor.RED + "NEVER" + "\n");
            list.append("\n");
        }
        menu.addButton(13, new ItemBuilder(Material.BARRIER)
                .name(ServerConstants.PRIMARY_COLOR + "Punishments")
                .lore(ChatColor.WHITE + (list.length() == 0 ? "This player has no punishments." : list.toString()))
                .build()
        );
    }

    public void addCosmeticsButton(Menu menu) {
        menu.addButton(14, new ItemBuilder(Material.CHEST)
                .name(ServerConstants.PRIMARY_COLOR + "Cosmetics")
                .lore(ChatColor.WHITE + "This player has no cosmetics.")
                .build()
        );
    }

    public void addFriendsButton(Menu menu, PlayerData target) {
        FriendData friends = this.friendManager.load(target);
        List<UUID> friendsList = friends.getFriends();
        StringBuilder list = new StringBuilder();
        for (UUID friend : friendsList) {
            PlayerData friendData = this.playerManager.getByUUID(friend);
            if (friendData != null) list.append(ChatColor.GREEN + " ■ " + ChatColor.WHITE + friendData.getName() + ChatColor.GRAY + " : " + ChatColor.WHITE + friend + "\n");
            else list.append(ChatColor.RED + " ■ " + ChatColor.WHITE + this.uuidManager.getName(friend) + ChatColor.GRAY + " : " + ChatColor.WHITE + friend + "\n");
        }

        menu.addButton(15, new ItemBuilder(Material.BOOK)
                .name(ServerConstants.PRIMARY_COLOR + "Friends")
                .lore(ChatColor.WHITE + (list.length() == 0 ? "This player has no friends." : list.toString()))
                .build()
        );
    }

}
