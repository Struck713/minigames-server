package com.noah.mg.player.log;

import com.noah.mg.database.repository.LogRepository.LogQuery;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Map;
import java.util.UUID;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** The {@code --option value} flags of /log. */
public final class LogSearchFlags {

    private static final Pattern FLAG = Pattern.compile("--(\\S+)(.*?)(?=\\s--|$)");
    // strict, so that a date such as 02-30-2024 is refused rather than moved to the 29th
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MM-dd-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final int DEFAULT_LIMIT = 20;
    private static final int HIGHEST_LIMIT = 100;

    private LogSearchFlags() { }

    /** A flag given twice takes its last value; one with no value is read as empty. */
    public static Map<String, String> read(String text) {
        return FLAG.matcher(text).results().collect(Collectors.toMap(
                (MatchResult flag) -> flag.group(1),
                flag -> flag.group(2).trim(),
                (first, last) -> last));
    }

    /** @throws IllegalArgumentException with a message for the user if a value is unusable. */
    public static LogQuery toQuery(UUID uuid, Map<String, String> flags) {
        String limit = flags.get("limit");
        String date = flags.get("date");
        return new LogQuery(uuid,
                flags.get("message"),
                date == null ? null : parseDate(date),
                limit == null ? DEFAULT_LIMIT : parseLimit(limit));
    }

    private static int parseLimit(String text) {
        String message = "The limit must be a number from 1 to " + HIGHEST_LIMIT + ".";
        int limit;
        try {
            limit = Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(message, exception);
        }
        if (limit < 1 || limit > HIGHEST_LIMIT) throw new IllegalArgumentException(message);
        return limit;
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text, DATE_FORMAT);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("The date must be a real date written as MM-DD-YYYY.", exception);
        }
    }

}
