package com.noah.mg.player.friends;

import com.google.common.collect.ImmutableList;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FriendCommand extends Command {

    private PlayerManager playerManager;
    private PlayerTransport playerTransport;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;

    public FriendCommand(PlayerManager playerManager,
                         PlayerTransport playerTransport,
                         UUIDManager uuidManager,
                         FriendManager friendManager,
                         StatisticsManager statisticsManager) {
        super("friend", Lang.helpMenu("Friend", "/friend list", "/friend add <name>", "/friend remove <name>"));
        this.playerManager = playerManager;
        this.playerTransport = playerTransport;
        this.uuidManager = uuidManager;
        this.friendManager = friendManager;
        this.statisticsManager = statisticsManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                new FriendMenu(player, this.playerManager, this.playerTransport, this.uuidManager, this.friendManager, this.statisticsManager);
                return CommandReturn.EXIT;
            }
        }

        if (args.length == 2) {
            boolean adding = args[0].equalsIgnoreCase("add");
            if (!adding && !args[0].equalsIgnoreCase("remove")) return CommandReturn.HELP;

            SlimePlayer target = this.playerManager.getByName(args[1]);
            if (player.equals(target)) {
                player.sendMessage(Lang.wrong("Friend", adding ? "You can't friend yourself." : "You can't un-friend yourself."));
                return CommandReturn.EXIT;
            }

            String targetName = target == null ? args[1] : target.getName();
            UUID onlineUuid = target == null ? null : target.getUUID();
            this.friendManager.getDatabase().call("look up " + targetName + " as a friend of " + player.getUUID(),
                    () -> {
                        UUID uuid = onlineUuid != null ? onlineUuid : this.uuidManager.getUUID(targetName);
                        return Pair.of(uuid, this.friendManager.load(player));
                    },
                    found -> {
                        UUID uuid = found.getLeft();
                        if (uuid == null) {
                            player.sendMessage(Lang.wrong("Friend", "%s does not exist.", targetName));
                        } else if (adding) {
                            this.add(player, uuid, targetName, found.getRight());
                        } else {
                            this.remove(player, uuid, targetName, found.getRight());
                        }
                    },
                    failure -> player.sendMessage(Lang.wrong("Friend", "Something went wrong. Please try again.")));
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }

    private void add(SlimePlayer player, UUID uuid, String targetName, FriendData data) {
        switch (data.relationTo(uuid)) {
            case FRIEND -> player.sendMessage(Lang.wrong("Friend", "You are already friends with %s.", targetName));
            case SENT_REQUEST -> player.sendMessage(Lang.wrong("Friend", "You have already sent a request to %s.", targetName));
            case REQUEST -> this.friendManager.acceptFriendRequest(player, uuid, targetName);
            case NONE -> this.friendManager.sendFriendRequest(player, uuid, targetName);
        }
    }

    private void remove(SlimePlayer player, UUID uuid, String targetName, FriendData data) {
        if (data.relationTo(uuid) != FriendData.Relation.FRIEND) {
            player.sendMessage(Lang.wrong("Friend", "You are not friends with %s!", targetName));
            return;
        }
        this.friendManager.removeFriend(player, uuid, targetName);
    }

    @Override
    public List<String> tabComplete(SlimePlayer data, String[] args) {
        if (args.length == 1) return Arrays.asList("add", "remove", "list");
        return ImmutableList.of();
    }
}
