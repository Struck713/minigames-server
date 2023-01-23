package com.noah.smg.player.data;

import com.noah.smg.database.Serializable;
import lombok.AllArgsConstructor;

import java.util.*;

@AllArgsConstructor
public class FriendData {

    public static final int SUCCESS = 0;
    public static final int INBOUND_ALREADY_REQUESTED = 1;
    public static final int OUTBOUND_ALREADY_REQUESTED = 2;

    private Map<UUID, Long> friends;
    private List<UUID> inboundRequests;
    private List<UUID> outboundRequests;

    public FriendData() {
        this.friends = new HashMap<>();
        this.inboundRequests = new ArrayList<>();
        this.outboundRequests = new ArrayList<>();
    }

    public boolean acceptRequest(UUID uuid) {
        if (!this.inboundRequests.contains(uuid)) return false;
        this.inboundRequests.remove(uuid);
        this.friends.put(uuid, System.currentTimeMillis());
        return true;
    }

    public int sendRequest(UUID uuid) {
        if (this.inboundRequests.contains(uuid)) return FriendData.INBOUND_ALREADY_REQUESTED;
        if (this.outboundRequests.contains(uuid)) return FriendData.OUTBOUND_ALREADY_REQUESTED;

        this.outboundRequests.add(uuid);
        return FriendData.SUCCESS;
    }

}
