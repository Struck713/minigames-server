package com.noah.mg.player.log;

import com.noah.mg.database.repository.LogRepository.LogQuery;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LogSearchFlagsTest {

    private static final UUID PLAYER = UUID.randomUUID();

    private static LogQuery query(String text) {
        return LogSearchFlags.toQuery(PLAYER, LogSearchFlags.read(text));
    }

    @Test
    void readsEveryFlagAndItsValue() {
        assertEquals(Map.of("limit", "50", "message", "hi there", "date", "01-31-2024"),
                LogSearchFlags.read("--limit 50 --message hi there --date 01-31-2024"));
    }

    @Test
    void defaultsToTwentyResultsWithNoFilters() {
        assertEquals(new LogQuery(PLAYER, null, null, 20), query("anything"));
    }

    @Test
    void buildsTheQueryFromTheFlags() {
        assertEquals(new LogQuery(PLAYER, "hi", LocalDate.of(2024, 2, 29), 100),
                query("--message hi --date 02-29-2024 --limit 100"));
    }

    @Test
    void rejectsBadLimits() {
        for (String limit : new String[] { "abc", "0", "-5", "101", "99999999999", "" }) {
            assertThrows(IllegalArgumentException.class, () -> query("--limit " + limit), limit);
        }
    }

    @Test
    void rejectsBadDates() {
        for (String date : new String[] { "13-45-2024", "02-30-2024", "2024-01-01", "today", "" }) {
            assertThrows(IllegalArgumentException.class, () -> query("--date " + date), date);
        }
    }

}
