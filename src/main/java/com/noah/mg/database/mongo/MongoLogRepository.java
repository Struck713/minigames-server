package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.repository.LogRepository;
import com.noah.mg.player.log.LogData;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

class MongoLogRepository implements LogRepository {

    private final Database database;

    MongoLogRepository(Database database) {
        this.database = database;
    }

    private MongoCollection<Document> logs() {
        return this.database.get("logs");
    }

    @Override
    public void insertAll(List<LogData> logs) {
        this.logs().insertMany(logs.stream().map(MongoLogRepository::encode).collect(Collectors.toList()));
    }

    @Override
    public List<LogData> search(LogQuery query) {
        List<Bson> filters = new ArrayList<>();
        if (query.messageStartsWith() != null) {
            filters.add(Filters.regex("message", "^(?i)" + Pattern.quote(query.messageStartsWith())));
        }
        if (query.date() != null) {
            // Local day boundaries, as Date values: the driver stores LocalDateTime as UTC.
            Date lower = Date.from(query.date().atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date upper = Date.from(query.date().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            filters.add(Filters.gte("date", lower));
            filters.add(Filters.lt("date", upper));
        }
        filters.add(new Document("uuid", query.uuid().toString()));

        List<LogData> results = new ArrayList<>();
        this.logs()
                .find(Filters.and(filters))
                .limit(query.limit())
                .map(MongoLogRepository::decode)
                .into(results);
        return results;
    }

    private static Document encode(LogData log) {
        return new Document()
                .append("uuid", log.getUUID().toString())
                .append("date", log.getDate())
                .append("message", log.getMessage())
                .append("flags", log.getFlags());
    }

    private static LogData decode(Document document) {
        List<String> flags = document.getList("flags", String.class);
        return new LogData(
                java.util.UUID.fromString(document.getString("uuid")),
                document.getDate("date"),
                document.getString("message"),
                flags.stream()
                        .map(LogData.Flags::valueOf)
                        .collect(Collectors.toList())
        );
    }

}
