package com.noah.smg.util;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;
import java.util.concurrent.TimeUnit;

public class TimeUtil {

    public static String format(long millis) {
        return format(millis, ", ");
    }

    public static String format(long millis, String separator) {
        long days = TimeUnit.MILLISECONDS.toDays(millis);
        long hours = TimeUnit.MILLISECONDS.toHours(millis) % 24;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;

        StringBuilder times = new StringBuilder();
        if (days != 0) times.append(Lang.number(days, "day") + separator);
        if (hours != 0) times.append(Lang.number(hours, "hour") + separator);
        if (minutes != 0) times.append(Lang.number(minutes, "minute") + separator);
        if (seconds != 0) times.append(Lang.number(seconds, "second") + separator);

        if (times.length() == 0) return "None";
        return times.substring(0, times.length() - separator.length());
    }

}
