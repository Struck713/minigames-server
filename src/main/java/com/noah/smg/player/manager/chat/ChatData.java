package com.noah.smg.player.manager.chat;

import java.util.UUID;

public class ChatData {

    private UUID uuid;
    private long date;
    private long timestamp;
    private String message;

    public ChatData(UUID uuid, long date, long timestamp, String message) {
        this.uuid = uuid;
        this.date = date;
        this.timestamp = timestamp;
        this.message = message;
    }

    public UUID getUUID() {
        return uuid;
    }

    public long getDate() {
        return date;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getMessage() {
        return message;
    }

}
