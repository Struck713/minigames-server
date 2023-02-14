package com.noah.mg.player.log;

import com.noah.mg.database.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bson.Document;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
public class LogData implements Serializable<LogData> {

    public static LogData from(Document document) {
        List<String> flags = document.getList("flags", String.class);
        return new LogData(
                UUID.fromString(document.getString("uuid")),
                document.getDate("date"),
                document.getString("message"),
                flags.stream()
                        .map(Flags::valueOf)
                        .collect(Collectors.toList())
        );
    }

    @Getter
    @AllArgsConstructor
    public enum Flags {

        SWEARING("Swearing"), SPAM("Spam"), STATUS("Status"), MUTED("Muted");

        private String name;

    }

    private UUID uuid;
    private Date date;
    private String message;
    private List<Flags> flags;

    public LogData(UUID uuid, Date date, String message, List<Flags> flags) {
        this.uuid = uuid;
        this.date = date;
        this.message = message;
        this.flags = flags;
    }

    public LogData(UUID uuid, Date date, String message, Flags... flags) {
        this(uuid, date, message, Arrays.asList(flags));
    }

    public UUID getUUID() {
        return this.uuid;
    }

    @Override
    public Document serialize() {
        return new Document()
                .append("uuid", this.uuid.toString())
                .append("date", this.date)
                .append("message", this.message)
                .append("flags", this.flags);
    }

    @Override
    public Class<LogData> getType() {
        return LogData.class;
    }
}
