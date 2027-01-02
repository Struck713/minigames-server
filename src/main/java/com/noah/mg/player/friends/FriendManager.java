package com.noah.mg.player.friends;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.FriendRepository;
import com.noah.mg.database.Pending;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;

import java.util.UUID;

public class FriendManager {

    private FriendRepository repository;
    private PlayerManager playerManager;
    private final DatabaseExecutor database;

    public FriendManager(FriendRepository repository, PlayerManager playerManager, DatabaseExecutor database) {
        this.repository = repository;
        this.playerManager = playerManager;
        this.database = database;
    }

    public Pending<FriendData> find(UUID uuid) {
        return this.database.prepare("load the friends of " + uuid, () -> this.repository.find(uuid));
    }

    public void sendFriendRequest(SlimePlayer player, UUID uuid, String name) {
        UUID sender = player.getUUID();
        String senderName = player.getName(); // read now, as they may have left once it is stored
        this.change(player, "send a friend request from " + sender + " to " + uuid,
                () -> this.repository.sendRequest(sender, uuid), () -> {
                    player.sendMessage(Lang.get("Friends", "Sent a friend request to %s.", name));
                    this.tell(uuid, Lang.get("Friends", "%s sent you a friend request.", senderName));
                });
    }

    public void acceptFriendRequest(SlimePlayer player, UUID uuid, String name) {
        UUID accepter = player.getUUID();
        String accepterName = player.getName(); // read now, as they may have left once it is stored
        this.change(player, "accept the friend request from " + uuid + " to " + accepter,
                () -> this.repository.acceptRequest(accepter, uuid), () -> {
                    player.sendMessage(Lang.get("Friends", "You accepted the friend request from %s.", name));
                    this.tell(uuid, Lang.get("Friends", "%s accepted your friend request.", accepterName));
                });
    }

    /** The one who asked is not told. */
    public void denyFriendRequest(SlimePlayer player, UUID uuid, String name) {
        UUID denier = player.getUUID();
        this.change(player, "deny the friend request from " + uuid + " to " + denier,
                () -> this.repository.denyRequest(denier, uuid),
                () -> player.sendMessage(Lang.get("Friends", "You denied the friend request from %s.", name)));
    }

    /** The one who was removed is not told. */
    public void removeFriend(SlimePlayer player, UUID uuid, String name) {
        UUID remover = player.getUUID();
        this.change(player, "remove " + uuid + " from the friends of " + remover,
                () -> this.repository.remove(remover, uuid),
                () -> player.sendMessage(Lang.get("Friends", "You removed %s from your friends list.", name)));
    }

    private void tell(UUID uuid, String message) {
        SlimePlayer online = this.playerManager.getByUUID(uuid);
        if (online != null) online.sendMessage(message);
    }

    private void change(SlimePlayer player, String description, Runnable write, Runnable done) {
        this.database.prepare(description, () -> {
            write.run();
            return null;
        }).then(ignored -> done.run(), () -> player.sendMessage(Lang.wrong("Friends", "Something went wrong. Please try again.")));
    }

}
