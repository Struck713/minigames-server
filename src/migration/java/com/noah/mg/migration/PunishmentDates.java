package com.noah.mg.migration;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Reads the punishment dates the legacy store wrote as text. Gson formatted them with the
 * JVM's en-US DateFormat, so the layout differs between Java versions: Java 8 puts no comma
 * after the year, newer releases do, and they may use a narrow no-break space before AM/PM.
 */
final class PunishmentDates {

    private static final List<DateTimeFormatter> FORMATS = List.of(
            DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm:ss a", Locale.US),
            DateTimeFormatter.ofPattern("MMM d, yyyy h:mm:ss a", Locale.US)
    );

    private PunishmentDates() { }

    /**
     * @return the parsed date, or {@code null} for a missing value.
     * @throws IllegalArgumentException if the text is in none of the known layouts.
     */
    static Date parse(Object value, ZoneId zone) {
        if (value == null) return null;
        if (value instanceof Date date) return date;

        String text = value.toString()
                .replace('\u202F', ' ')
                .replace('\u00A0', ' ')
                .trim()
                .replaceAll("\\s+", " ");

        for (DateTimeFormatter format : FORMATS) {
            try {
                LocalDateTime local = LocalDateTime.parse(text, format);
                return Date.from(local.atZone(zone).toInstant());
            } catch (DateTimeParseException ignored) {
                // try the next layout
            }
        }
        try {
            return Date.from(Instant.parse(text));
        } catch (DateTimeParseException ignored) {
            throw new IllegalArgumentException("unreadable date \"" + value + "\"");
        }
    }

}
