package com.noah.smg.command.commands;

import com.noah.smg.Hub;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.hub.inventory.FriendInventory;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.UUIDManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.friends.FriendData;
import com.noah.smg.player.friends.FriendManager;
import com.noah.smg.util.Lang;

import java.util.UUID;

public class FriendCommand extends Command {

    private Hub plugin;
    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private FriendManager friendManager;

    public FriendCommand(Hub plugin, PlayerManager playerManager, UUIDManager uuidManager, FriendManager friendManager) {
        super("friend", Lang.helpMenu("Friend", "Listing commands:", "/friend", "/friend add <name>", "/friend remove <name>"));
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.uuidManager = uuidManager;
        this.friendManager = friendManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {

        if (args.length == 0) {
            new FriendInventory(this.plugin, player, this.uuidManager, this.friendManager);
            return CommandReturn.EXIT;
        }

        if (args.length == 2) {
            String targetName = args[1];
            if (args[0].equalsIgnoreCase("add")) {
                PlayerData target = this.playerManager.getByName(targetName);

                if (target == null) {
                    UUID uuid = this.uuidManager.getUUID(targetName);
                    if (uuid == null) {
                        player.sendMessage(Lang.wrong("Friend", "%s has never played on this server.", targetName));
                        return CommandReturn.EXIT;
                    }

                    if (this.friendManager.hasRequest(player, uuid)) {
                        this.friendManager.acceptFriendRequest(player, uuid, targetName);
                        return CommandReturn.EXIT;
                    }

                    this.friendManager.sendFriendRequest(player, uuid, targetName);
                    return CommandReturn.EXIT;
                }

                if (target.equals(player)) {
                    player.sendMessage(Lang.wrong("Friend", "You can't friend yourself."));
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
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }

}
