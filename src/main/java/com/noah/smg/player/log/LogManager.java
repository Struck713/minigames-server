package com.noah.smg.player.log;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.database.Database;
import com.noah.smg.util.TimeUtil;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class LogManager {

    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{2}-\\d{2}-\\d{4}$");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM-dd-yyyy", ServerConstants.LOCALE);

    private Logger logger = Logger.getLogger("Log");
    private Hub plugin;
    private Database database;
    private BukkitTask task;
    private List<LogData> list;

    public LogManager(Hub plugin, Database database) {
        this.plugin = plugin;
        this.database = database;
        this.list = new ArrayList<>();
        this.setup();
    }

    private void setup() {
        this.task = new BukkitRunnable() {
            @Override
            public void run() {
                if (list.isEmpty()) return;
                MongoCollection<Document> collection = database.get("logs");
                collection.insertMany(list.stream().map(LogData::serialize).collect(Collectors.toList()));
                logger.info("Pushed " + list.size() + " messages to the logging database.");
                list.clear();
            }
        }.runTaskTimerAsynchronously(this.plugin, 0L, (20L * 60L));
    }

    public void force() {
        this.task.cancel();
        this.setup();
    }

    public void log(LogData logData) {
        this.logger.info("[" + TimeUtil.format(logData.getDate()) + "] " + logData.getUUID() + ": " + logData.getMessage());
        list.add(logData);
    }

    public void search(UUID uuid, Map<String, String> flags, Consumer<List<LogData>> callback) {
        MongoCollection<Document> collection = database.get("logs");
        List<Bson> filters = new ArrayList<>();

        int limit = 20;
        if (flags.containsKey("message")) filters.add(Filters.regex("message", "^(?i)" + Pattern.quote(flags.get("message"))));
        if (flags.containsKey("limit")) limit = Integer.parseInt(flags.get("limit"));

        if (flags.containsKey("date")) {
            String date = flags.get("date");
            if (DATE_PATTERN.matcher(date).matches()) {
                LocalDate localDate = LocalDate.parse(date, LogManager.DATE_FORMAT);
                LocalDateTime lower = localDate.atStartOfDay();
                LocalDateTime upper = localDate.atTime(23, 59);
                filters.add(Filters.gte("date", lower));
                filters.add(Filters.lt("date", upper));
            }
        }

        if (filters.isEmpty()) callback.accept(Arrays.asList());

        filters.add(new Document("uuid", uuid.toString()));

        List<LogData> ret = new ArrayList<>();
        Bson search = Filters.and(filters);
        collection.find(search)
                .limit(limit)
                .map(LogData::from)
                .into(ret);
        callback.accept(ret);
    }

    // ASYNC WITH CALLBACK
    @Deprecated
    public void getByDate(UUID uuid, String dateString, Consumer<List<LogData>> callback) {
        new BukkitRunnable() {
            @Override
            public void run() {
                LocalDate date = LocalDate.parse(dateString, LogManager.DATE_FORMAT);
                List<LogData> ret = new ArrayList<>();
                MongoCollection<Document> collection = database.get("logs");
                LocalDateTime lower = date.atStartOfDay();
                LocalDateTime upper = date.atTime(23, 59);

                Bson search = Filters.and(new Document("uuid", uuid.toString()), Filters.gte("date", lower), Filters.lt("date", upper));
                collection.find(search)
                        .map(LogData::from)
                        .into(ret);
                callback.accept(ret);
            }
        }.runTaskAsynchronously(this.plugin);
    }

    @Deprecated
    public void getByMessage(UUID uuid, String message, Consumer<List<LogData>> callback) {
        new BukkitRunnable() {
            @Override
            public void run() {
                List<LogData> ret = new ArrayList<>();
                MongoCollection<Document> collection = database.get("logs");
                collection.find(Filters.and(new Document("uuid", uuid.toString()), Filters.regex("message", "^(?i)" + Pattern.quote(message))))
                        .map(LogData::from)
                        .into(ret);
                callback.accept(ret);
            }
        }.runTaskAsynchronously(this.plugin);
    }

    public List<LogData> getQueue() {
        return this.list;
    }

}
