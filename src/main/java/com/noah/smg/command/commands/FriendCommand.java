package com.noah.smg.command.commands;

import com.google.common.collect.ImmutableList;
import com.noah.smg.Hub;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.hub.inventory.FriendInventory;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.friends.FriendData;
import com.noah.smg.player.friends.FriendManager;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.util.Lang;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FriendCommand extends Command {

    private Hub plugin;
    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;

    public FriendCommand(Hub plugin, PlayerManager playerManager, UUIDManager uuidManager, FriendManager friendManager, StatisticsManager statisticsManager) {
        super("friend", Lang.helpMenu("Friend", "Listing commands:", "/friend list", "/friend add <name>", "/friend remove <name>"));
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.uuidManager = uuidManager;
        this.friendManager = friendManager;
        this.statisticsManager = statisticsManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                new FriendInventory(this.plugin, player, this.playerManager, this.uuidManager, this.friendManager, this.statisticsManager);
                return CommandReturn.EXIT;
            }
        }

        if (args.length == 2) {
            String targetName = args[1];
            if (args[0].equalsIgnoreCase("add")) {
                PlayerData target = this.playerManager.getByName(targetName);

                if (player.equals(target)) {
                    player.sendMessage(Lang.wrong("Friend", "You can't friend yourself."));
                    return CommandReturn.EXIT;
                }

                if (target == null) {
                    UUID uuid = this.uuidManager.getUUID(targetName);
                    if (uuid == null) {
                        player.sendMessage(Lang.wrong("Friend", "%s does not exist.", targetName));
                        return CommandReturn.EXIT;
                    }

                    if (this.friendManager.hasSentRequest(player, uuid)) {
                        player.sendMessage(Lang.wrong("Friend", "You have already sent a request to %s.", targetName));
                        return CommandReturn.EXIT;
                    }

                    if (this.friendManager.hasRequest(player, uuid)) {
                        this.friendManager.acceptFriendRequest(player, uuid, targetName);
                        return CommandReturn.EXIT;
                    }

                    this.friendManager.sendFriendRequest(player, uuid, targetName);
                    return CommandReturn.EXIT;
                }

                if (this.friendManager.hasSentRequest(player, target)) {
                    player.sendMessage(Lang.wrong("Friend", "You have already sent a request to %s.", targetName));
                    return CommandReturn.EXIT;
                }

                if (this.friendManager.hasRequest(player, target)) {
                    this.friendManager.acceptFriendRequest(player, target);
                    return CommandReturn.EXIT;
                }

                this.friendManager.sendFriendRequest(player, target);
                return CommandReturn.EXIT;
            }

            if (args[0].equalsIgnoreCase("remove")) {
                PlayerData target = this.playerManager.getByName(targetName);

                if (player.equals(target)) {
                    player.sendMessage(Lang.wrong("Friend", "You can't un-friend yourself."));
                    return CommandReturn.EXIT;
                }

                if (target == null) {
                    UUID uuid = this.uuidManager.getUUID(targetName);
                    if (uuid == null) {
                        player.sendMessage(Lang.wrong("Friend", "%s does not exist.", targetName));
                        return CommandReturn.EXIT;
                    }

                    if (!this.friendManager.hasFriend(player, uuid)) {
                        player.sendMessage(Lang.wrong("Friend", "You are not friends with %s!", targetName));
                        return CommandReturn.EXIT;
                    }

                    this.friendManager.removeFriend(player, uuid, targetName);
                    return CommandReturn.EXIT;
                }

                if (this.friendManager.hasFriend(player, target)) {
                    this.friendManager.removeFriend(player, target);
                    return CommandReturn.EXIT;
                }

                this.friendManager.removeFriend(player, target);
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(PlayerData data, String[] args) {
        if (args.length == 1) return Arrays.asList("add", "remove", "list");
        return ImmutableList.of();
    }
}
