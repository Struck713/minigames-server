package com.noah.mg.database.repository;

import com.noah.mg.player.friends.FriendData;

import java.util.UUID;

public interface FriendRepository {

    /** @return the friend data, or {@code null} if none is stored. */
    FriendData find(UUID uuid);

    void sendRequest(UUID sender, UUID target);

    void acceptRequest(UUID accepter, UUID requester);

    void remove(UUID player, UUID other);

}
