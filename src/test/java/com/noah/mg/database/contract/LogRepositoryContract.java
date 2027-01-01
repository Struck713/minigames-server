package com.noah.mg.database.contract;

import com.noah.mg.database.repository.LogRepository.LogQuery;
import com.noah.mg.player.log.LogData;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class LogRepositoryContract extends StoreContract {

    private static LogData log(UUID uuid, String message) {
        return new LogData(uuid, new Date(), message, LogData.Flags.STATUS);
    }

    @Test
    void searchReturnsOnlyTheRequestedPlayersLogs() {
        UUID a = uuid();
        UUID b = uuid();
        store.logs().insertAll(List.of(log(a, "one"), log(a, "two"), log(b, "three")));

        List<LogData> found = store.logs().search(new LogQuery(a, null, null, 20));
        assertEquals(2, found.size());
        assertTrue(found.stream().allMatch(l -> l.getUUID().equals(a)));
    }

    @Test
    void messageFilterMatchesPrefixIgnoringCase() {
        UUID a = uuid();
        store.logs().insertAll(List.of(log(a, "Hello there"), log(a, "hello again"), log(a, "say hello")));

        assertEquals(2, store.logs().search(new LogQuery(a, "hello", null, 20)).size());
    }

    @Test
    void limitCapsTheResults() {
        UUID a = uuid();
        store.logs().insertAll(List.of(log(a, "one"), log(a, "two"), log(a, "three")));

        assertEquals(1, store.logs().search(new LogQuery(a, null, null, 1)).size());
    }

    @Test
    void dateFilterKeepsTodaysLogs() {
        UUID a = uuid();
        store.logs().insertAll(List.of(log(a, "today")));

        assertEquals(1, store.logs().search(new LogQuery(a, null, LocalDate.now(), 20)).size());
    }

    @Test
    void dateFilterExcludesOtherDaysAndCombinesWithTheMessageFilter() {
        UUID a = uuid();
        store.logs().insertAll(List.of(log(a, "hello"), log(a, "goodbye")));

        assertEquals(0, store.logs().search(new LogQuery(a, null, LocalDate.now().minusDays(2), 20)).size());
        assertEquals(1, store.logs().search(new LogQuery(a, "hello", LocalDate.now(), 20)).size());
    }

    @Test
    void messageFilterTreatsSqlAndPatternCharactersAsText() {
        UUID a = uuid();
        store.logs().insertAll(List.of(log(a, "100% sure"), log(a, "1000 coins"), log(a, "' OR 1=1 --")));

        assertEquals(1, store.logs().search(new LogQuery(a, "100%", null, 20)).size());
        assertEquals(1, store.logs().search(new LogQuery(a, "' OR 1=1", null, 20)).size());
    }

    @Test
    void anUnknownPlayerDoesNotBlockTheRestOfTheBatch() {
        UUID known = storedPlayer();
        UUID unknown = uuid();
        store.logs().insertAll(List.of(log(known, "one"), log(unknown, "two")));

        assertEquals(1, store.logs().search(new LogQuery(known, null, null, 20)).size());
        assertEquals(1, store.logs().search(new LogQuery(unknown, null, null, 20)).size());
    }

}
