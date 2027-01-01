package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.LogRepository;
import com.noah.mg.player.log.LogData;

import javax.sql.DataSource;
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

class PostgresLogRepository implements LogRepository {

    private final DataSource dataSource;

    PostgresLogRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void insertAll(List<LogData> logs) {
        if (logs.isEmpty()) return;
        Db.write(this.dataSource, connection -> {
            for (UUID uuid : logs.stream().map(LogData::getUUID).distinct().toList()) {
                PlayerRows.ensureExists(connection, uuid);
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

    @Override
    public List<LogData> search(LogQuery query) {
        StringBuilder sql = new StringBuilder("SELECT player, date, message, flags FROM logs WHERE player = ?");
        if (query.messageStartsWith() != null) {
            sql.append(" AND starts_with(lower(message), lower(?))");
        }
        if (query.date() != null) {
            sql.append(" AND date >= ? AND date < ?");
        }
        sql.append(" ORDER BY id LIMIT ?");

        return Db.read(this.dataSource, connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                int index = 1;
                statement.setObject(index++, query.uuid());
                if (query.messageStartsWith() != null) {
                    statement.setString(index++, query.messageStartsWith());
                }
                if (query.date() != null) {
                    // Uses the server's local day, the same as the Mongo store did.
                    statement.setTimestamp(index++, startOfDay(query.date()));
                    statement.setTimestamp(index++, startOfDay(query.date().plusDays(1)));
                }
                statement.setInt(index, query.limit());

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
