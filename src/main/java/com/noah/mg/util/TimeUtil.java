package com.noah.mg.util;

import com.noah.mg.ServerConstants;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TimeUtil {

    public static final DateTimeFormatter DEFAULT_FORMAT =  DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss", ServerConstants.LOCALE);
    public static final DateTimeFormatter DEFAULT_FORMAT_12 = DateTimeFormatter.ofPattern("MM-dd-yyyy hh:mm:ss a", ServerConstants.LOCALE);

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

    public static String formatSmall(long millis) {
        return formatSmall(millis, ", ");
    }

    public static String formatSmall(long millis, String separator) {
        long days = TimeUnit.MILLISECONDS.toDays(millis);
        long hours = TimeUnit.MILLISECONDS.toHours(millis) % 24;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;

        StringBuilder times = new StringBuilder();
        if (days != 0) times.append(days + "d" + separator);
        if (hours != 0) times.append(hours + "h" + separator);
        if (minutes != 0) times.append(minutes + "m" + separator);
        if (seconds != 0) times.append(seconds + "s" + separator);

        if (times.length() == 0) return "None";
        return times.substring(0, times.length() - separator.length());
    }


    public static String format(Date date) {
        return DEFAULT_FORMAT.format(TimeUtil.convert(date));
    }

    public static String format(LocalDateTime date) {
        return DEFAULT_FORMAT.format(date);
    }

    public static LocalDateTime convert(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ServerConstants.TIME_ZONE);
    }

}
