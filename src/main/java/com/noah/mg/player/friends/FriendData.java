package com.noah.mg.player.friends;

import lombok.AllArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class FriendData {

    public enum Relation { FRIEND, REQUEST, SENT_REQUEST, NONE }

    private UUID uuid;
    private List<UUID> friends;
    private List<UUID> requests;
    private List<UUID> sentRequests;

    public Relation relationTo(UUID uuid) {
        if (this.getFriends().contains(uuid)) return Relation.FRIEND;
        if (this.getRequests().contains(uuid)) return Relation.REQUEST;
        if (this.getSentRequests().contains(uuid)) return Relation.SENT_REQUEST;
        return Relation.NONE;
    }

    public UUID getUUID() {
        return uuid;
    }

    public List<UUID> getFriends() {
        if (this.friends == null) return Collections.emptyList();
        return this.friends;
    }

    public List<UUID> getRequests() {
        if (requests == null) return Collections.emptyList();
        return this.requests;
    }

    public List<UUID> getSentRequests() {
        if (this.sentRequests == null) return Collections.emptyList();
        return this.sentRequests;
    }
}
