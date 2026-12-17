package com.noah.mg.player.log;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.database.repository.LogRepository;
import com.noah.mg.database.repository.LogRepository.LogQuery;
import com.noah.mg.util.TimeUtil;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class LogManager {

    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{2}-\\d{2}-\\d{4}$");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM-dd-yyyy", ServerConstants.LOCALE);

    private Logger logger = Logger.getLogger("Log");
    private Hub plugin;
    private LogRepository repository;
    private BukkitTask task;
    private final Queue<LogData> queue;

    public LogManager(Hub plugin, LogRepository repository) {
        this.plugin = plugin;
        this.repository = repository;
        this.queue = new java.util.concurrent.ConcurrentLinkedQueue<>();
        this.setup();
    }

    private void setup() {
        this.task = new BukkitRunnable() {
            @Override
            public void run() {
                flush();
            }
        }.runTaskTimerAsynchronously(this.plugin, 0L, (20L * 60L));
    }

    /**
     * Writes everything queued so far. Safe to call from any thread; each entry is written once.
     * Synchronized so a caller waits for a flush already running on the timer thread to finish.
     */
    public synchronized void flush() {
        List<LogData> batch = new ArrayList<>();
        LogData next;
        while ((next = this.queue.poll()) != null) batch.add(next);
        if (batch.isEmpty()) return;

        try {
            this.repository.insertAll(batch);
        } catch (RuntimeException e) {
            // Put the batch back so the next flush retries it. Dropping it here would lose
            // logs for as long as the database is unavailable.
            this.queue.addAll(batch);
            this.logger.warning("Could not push " + batch.size() + " messages to the logging database, will retry: " + e.getMessage());
            return;
        }
        this.logger.info("Pushed " + batch.size() + " messages to the logging database.");
    }

    /**
     * Stops the timer and writes what is left. Call before the database closes: Bukkit only cancels
     * plugin tasks after onDisable returns, so the timer could otherwise write to a closed pool.
     */
    public void shutdown() {
        this.task.cancel();
        // Waits for a timer flush that is already running, then writes anything it left behind.
        this.flush();
    }

    public void force() {
        this.flush();
        this.task.cancel();
        this.setup();
    }

    public void log(LogData logData) {
        this.logger.info("[" + TimeUtil.format(logData.getDate()) + "] " + logData.getUUID() + ": " + logData.getMessage());
        this.queue.add(logData);
    }

    public void search(UUID uuid, Map<String, String> flags, Consumer<List<LogData>> callback) {
        int limit = 20;
        if (flags.containsKey("limit")) limit = Integer.parseInt(flags.get("limit"));

        String message = flags.containsKey("message") ? flags.get("message") : null;

        LocalDate date = null;
        if (flags.containsKey("date") && DATE_PATTERN.matcher(flags.get("date")).matches()) {
            date = LocalDate.parse(flags.get("date"), DATE_FORMAT);
        }

        callback.accept(this.repository.search(new LogQuery(uuid, message, date, limit)));
    }

    public Queue<LogData> getQueue() {
        return this.queue;
    }

}
