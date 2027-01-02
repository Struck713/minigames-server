package com.noah.mg.player.friends;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.repository.FriendRepository;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import lombok.Getter;

import java.util.UUID;

public class FriendManager {

    private FriendRepository repository;
    @Getter private final DatabaseExecutor database;

    public FriendManager(FriendRepository repository, DatabaseExecutor database) {
        this.repository = repository;
        this.database = database;
    }

    public FriendData load(SlimePlayer player) {
        return this.repository.find(player.getUUID());
    }

    public void sendFriendRequest(SlimePlayer player, SlimePlayer target) {
        String playerName = player.getName();
        this.sendFriendRequest(player, target.getUUID(), target.getName(),
                () -> target.sendMessage(Lang.get("Friends", "%s sent you a friend request.", playerName)));
    }

    public void sendFriendRequest(SlimePlayer player, UUID uuid, String name) {
        this.sendFriendRequest(player, uuid, name, () -> { });
    }

    private void sendFriendRequest(SlimePlayer player, UUID uuid, String name, Runnable sent) {
        UUID sender = player.getUUID();
        this.change(player, "send a friend request from " + sender + " to " + uuid,
                () -> this.repository.sendRequest(sender, uuid), () -> {
                    player.sendMessage(Lang.get("Friends", "Sent a friend request to %s.", name));
                    sent.run();
                });
    }

    public void acceptFriendRequest(SlimePlayer player, SlimePlayer target) {
        String playerName = player.getName();
        this.acceptFriendRequest(player, target.getUUID(), target.getName(),
                () -> target.sendMessage(Lang.get("Friends", "%s accepted your friend request.", playerName)));
    }

    public void acceptFriendRequest(SlimePlayer player, UUID uuid, String name) {
        this.acceptFriendRequest(player, uuid, name, () -> { });
    }

    private void acceptFriendRequest(SlimePlayer player, UUID uuid, String name, Runnable accepted) {
        UUID accepter = player.getUUID();
        this.change(player, "accept the friend request from " + uuid + " to " + accepter,
                () -> this.repository.acceptRequest(accepter, uuid), () -> {
                    player.sendMessage(Lang.get("Friends", "You accepted the friend request from %s.", name));
                    accepted.run();
                });
    }

    /** Sends no message, so that it can run off the main thread. */
    public void denyFriendRequest(SlimePlayer player, UUID uuid) {
        this.repository.denyRequest(player.getUUID(), uuid);
    }

    public void removeFriend(SlimePlayer player, SlimePlayer target) {
        this.removeFriend(player, target.getUUID(), target.getName());
    }

    public void removeFriend(SlimePlayer player, UUID uuid, String name) {
        UUID remover = player.getUUID();
        this.change(player, "remove " + uuid + " from the friends of " + remover,
                () -> this.repository.remove(remover, uuid),
                () -> player.sendMessage(Lang.get("Friends", "You removed %s from your friends list.", name)));
    }

    private void change(SlimePlayer player, String description, Runnable write, Runnable done) {
        this.database.call(description, () -> {
            write.run();
            return null;
        }, ignored -> done.run(), failure -> player.sendMessage(Lang.wrong("Friends", "Something went wrong. Please try again.")));
    }

}
