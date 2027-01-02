package com.noah.mg.util;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeUtilTest {

    private static final long ONE_OF_EACH = Duration.ofDays(1).plusHours(1).plusMinutes(1).plusSeconds(1).toMillis();

    @Test
    void namesEveryUnit() {
        assertEquals("1 day, 1 hour, 1 minute, 1 second", TimeUtil.format(ONE_OF_EACH));
        assertEquals("1d, 1h, 1m, 1s", TimeUtil.formatSmall(ONE_OF_EACH));
    }

    @Test
    void usesThePluralForMoreThanOne() {
        assertEquals("2 days, 3 seconds", TimeUtil.format(Duration.ofDays(2).plusSeconds(3).toMillis()));
    }

    @Test
    void leavesOutUnitsThatAreZero() {
        assertEquals("2h 5s", TimeUtil.formatSmall(Duration.ofHours(2).plusSeconds(5).toMillis(), " "));
    }

    @Test
    void saysNoneForLessThanASecond() {
        assertEquals("None", TimeUtil.format(999));
        assertEquals("None", TimeUtil.formatSmall(0));
    }
}
