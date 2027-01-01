package com.noah.mg.player.friends;

import com.noah.mg.database.repository.FriendRepository;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;

import java.util.UUID;

public class FriendManager {

    private FriendRepository repository;

    public FriendManager(FriendRepository repository) {
        this.repository = repository;
    }

    public FriendData load(SlimePlayer player) {
        UUID uuid = player.getUUID();
        FriendData stored = this.repository.find(uuid);
        return stored == null ? new FriendData(uuid, null, null, null) : stored;
    }

    public void sendFriendRequest(SlimePlayer player, SlimePlayer target) {
        this.sendFriendRequest(player, target.getUUID(), target.getName());
        target.sendMessage(Lang.get("Friends", "%s sent you a friend request.", player.getName()));
    }

    public void sendFriendRequest(SlimePlayer player, UUID uuid, String name) {
        this.repository.sendRequest(player.getUUID(), uuid);
        player.sendMessage(Lang.get("Friends", "Sent a friend request to %s.", name));
    }

    public void acceptFriendRequest(SlimePlayer player, SlimePlayer target) {
        this.acceptFriendRequest(player, target.getUUID(), target.getName());
        target.sendMessage(Lang.get("Friends", "%s accepted your friend request.", player.getName()));
    }

    public void acceptFriendRequest(SlimePlayer player, UUID uuid, String name) {
        this.repository.acceptRequest(player.getUUID(), uuid);
        player.sendMessage(Lang.get("Friends", "You accepted the friend request from %s.", name));
    }

    public void removeFriend(SlimePlayer player, SlimePlayer target) {
        this.removeFriend(player, target.getUUID(), target.getName());
    }

    public void removeFriend(SlimePlayer player, UUID uuid, String name) {
        this.repository.remove(player.getUUID(), uuid);
        player.sendMessage(Lang.get("Friends", "You removed %s from your friends list.", name));
    }

}
