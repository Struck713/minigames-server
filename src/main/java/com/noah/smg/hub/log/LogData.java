package com.noah.smg.hub.log;

import com.noah.smg.database.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
public class LogData implements Serializable {

    @Getter
    @AllArgsConstructor
    public enum Flags {

        SWEARING("Swearing"), SPAM("Spam");

        private String name;

    }

    private UUID uuid;
    private Date date;
    private String message;
    private List<Flags> flags;

    public LogData(UUID uuid, Date date, String message, Flags... flags) {
        this.uuid = uuid;
        this.date = date;
        this.message = message;
        this.flags = Arrays.asList(flags);
    }

    public UUID getUUID() {
        return this.uuid;
    }


}
