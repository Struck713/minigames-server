package com.noah.mg.database.repository;

import com.noah.mg.player.friends.FriendData;

import java.util.UUID;

public interface FriendRepository {

    /** @return the friend data, with empty lists if none is stored. Never {@code null}. */
    FriendData find(UUID uuid) throws RepositoryException;

    void sendRequest(UUID sender, UUID target) throws RepositoryException;

    void acceptRequest(UUID accepter, UUID requester) throws RepositoryException;

    /** Deletes the pending request {@code requester} sent to {@code denier}, if there is one. */
    void denyRequest(UUID denier, UUID requester) throws RepositoryException;

    void remove(UUID player, UUID other) throws RepositoryException;

}
