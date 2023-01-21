package com.noah.smg.hub.log;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.Hub;
import com.noah.smg.database.Database;
import org.bson.Document;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class LogManager {

    private Logger DEBUG = Logger.getLogger("Message Log");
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
                list.clear();
            }
        }.runTaskTimerAsynchronously(plugin, 0L, (20L * 60L));
    }

    public void force() {
        this.task.cancel();
        this.setup();
    }

    public void log(LogData logData) {
        list.add(logData);
    }

    public List<LogData> getByDate(UUID uuid, int day, int month, int year) {
        List<LogData> ret = new ArrayList<>();
        MongoCollection<Document> collection = this.database.get("logs");

        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, 0, 0, 0);
        Date lower = calendar.getTime();

        calendar.set(year, month, day, 23, 59, 59);
        Date upper = calendar.getTime();
        collection.find(Filters.and(new Document("uuid", uuid.toString()), Filters.gte("date", lower), Filters.lt("date", upper)))
                .map(LogData::from)
                .into(ret);
        return ret;
    }


    public List<LogData> getByMessage(UUID uuid, String message) {
        List<LogData> ret = new ArrayList<>();
        MongoCollection<Document> collection = this.database.get("logs");
        collection.find(Filters.and(new Document("uuid", uuid.toString()), Filters.regex("message", "^(?i)" + Pattern.quote(message))))
                .map(LogData::from)
                .into(ret);
        return ret;
    }

    public List<LogData> getQueue() {
        return this.list;
    }

}
