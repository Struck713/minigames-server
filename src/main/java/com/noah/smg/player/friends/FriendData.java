package com.noah.smg.player.friends;

import com.noah.smg.database.Serializable;
import com.noah.smg.player.data.PlayerData;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class FriendData implements Serializable<FriendData> {

    public static final int FRIEND = 1;
    public static final int REQUEST = 2;
    public static final int SENT_REQUEST = 3;
    public static final int SUCCESS = 0;

    private UUID uuid;
    private List<UUID> friends;
    private List<UUID> requests;
    private List<UUID> sentRequests;

    public int evaluate(PlayerData data) {
        return this.evaluate(data.getUUID());
    }

    public int evaluate(UUID uuid) {
        if (this.getFriends().contains(uuid)) return FRIEND;
        if (this.getRequests().contains(uuid)) return REQUEST;
        if (this.getSentRequests().contains(uuid)) return SENT_REQUEST;
        return SUCCESS;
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

    @Override
    public Class<FriendData> getType() {
        return FriendData.class;
    }
}
