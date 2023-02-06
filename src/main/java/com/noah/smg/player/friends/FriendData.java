package com.noah.smg.player.friends;

import com.noah.smg.database.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class FriendData implements Serializable<FriendData> {

    private UUID uuid;
    private List<UUID> friends;
    private List<UUID> requests;
    private List<UUID> sentRequests;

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

    @Override
    public Class<FriendData> getType() {
        return FriendData.class;
    }
}
