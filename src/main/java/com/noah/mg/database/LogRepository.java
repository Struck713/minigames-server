package com.noah.mg.database;

import com.noah.mg.player.log.LogData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

public class LogRepository {

    public record LogQuery(UUID uuid, String messageStartsWith, LocalDate date, int limit) { }

    /** A null message or date bound falls back to a value that matches every row, which turns that filter off. */
    private static final String SEARCH = """
            SELECT player, date, message, flags FROM logs
            WHERE player = ?
              AND starts_with(lower(message), lower(COALESCE(?, '')))
              AND date >= COALESCE(?::timestamptz, '-infinity')
              AND date < COALESCE(?::timestamptz, 'infinity')
            ORDER BY id LIMIT ?
            """;

    private final DataSource dataSource;
    private final PlayerRepository playersRepository;

    public LogRepository(DataSource dataSource, PlayerRepository playersRepository) {
        this.dataSource = dataSource;
        this.playersRepository = playersRepository;
    }

    /** Stores the logs in one batch. Unlike other writes, this accepts players that are not stored yet. */
    public void insertAll(List<LogData> logs) {
        if (logs.isEmpty()) return;
        Db.write(this.dataSource, connection -> {
            // A failed batch is retried whole, so one unknown player would otherwise block every log in it.
            for (UUID uuid : logs.stream().map(LogData::getUUID).distinct().toList()) {
                this.playersRepository.ensureExists(connection, uuid);
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO logs (player, date, message, flags) VALUES (?, ?, ?, ?)")) {
                for (LogData log : logs) {
                    statement.setObject(1, log.getUUID());
                    statement.setTimestamp(2, new Timestamp(log.getDate().getTime()));
                    statement.setString(3, log.getMessage());
                    statement.setArray(4, flagsArray(connection, log));
                    statement.addBatch();
                }
                statement.executeBatch();
            }
            return null;
        });
    }

    /** Searches one player's logs. {@code null} message or date means no filter on that field. */
    public List<LogData> search(LogQuery query) {
        // Uses the server's local day.
        Timestamp from = query.date() == null ? null : startOfDay(query.date());
        Timestamp to = query.date() == null ? null : startOfDay(query.date().plusDays(1));

        return Db.read(this.dataSource, connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SEARCH)) {
                statement.setObject(1, query.uuid());
                statement.setString(2, query.messageStartsWith());
                statement.setTimestamp(3, from);
                statement.setTimestamp(4, to);
                statement.setInt(5, query.limit());

                List<LogData> results = new ArrayList<>();
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) results.add(read(rs));
                }
                return results;
            }
        });
    }

    private static java.sql.Array flagsArray(Connection connection, LogData log) throws SQLException {
        String[] names = log.getFlags().stream().map(Enum::name).toArray(String[]::new);
        return connection.createArrayOf("text", names);
    }

    private static LogData read(ResultSet rs) throws SQLException {
        java.sql.Array array = rs.getArray("flags");
        String[] names = (String[]) array.getArray();
        List<LogData.Flags> flags = new ArrayList<>();
        for (String name : names) flags.add(LogData.Flags.valueOf(name));

        return new LogData(
                rs.getObject("player", UUID.class),
                Date.from(rs.getTimestamp("date").toInstant()),
                rs.getString("message"),
                flags
        );
    }

    private static Timestamp startOfDay(LocalDate day) {
        return Timestamp.from(day.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

}
