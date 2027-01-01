package com.noah.mg.database.repository;

import com.noah.mg.player.log.LogData;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LogRepository {

    /** Stores the logs in one batch. Unlike other writes, this accepts players that are not stored yet. */
    void insertAll(List<LogData> logs) throws RepositoryException;

    /** Searches one player's logs. {@code null} message or date means no filter on that field. */
    List<LogData> search(LogQuery query) throws RepositoryException;

    record LogQuery(UUID uuid, String messageStartsWith, LocalDate date, int limit) { }

}
