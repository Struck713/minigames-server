package com.noah.mg.player.punish;

import com.noah.mg.util.TimeUtil;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What staff typed after the name in /ban and /mute. A {@code null} duration is permanent. */
public record PunishmentTerms(Duration duration, String reason) {

    private static final Pattern DURATION = Pattern.compile("(\\d+)([mhdw])", Pattern.CASE_INSENSITIVE);
    private static final Duration LONGEST = Duration.ofDays(36500);

    /**
     * @return empty if there is no reason.
     * @throws IllegalArgumentException if the first word is a duration that is zero or too long.
     */
    public static Optional<PunishmentTerms> parse(String[] words) {
        if (words.length == 0) return Optional.empty();

        Matcher matcher = DURATION.matcher(words[0]);
        Duration duration = matcher.matches() ? toDuration(matcher.group(1), matcher.group(2)) : null;
        String reason = String.join(" ", Arrays.copyOfRange(words, duration == null ? 0 : 1, words.length));
        return reason.isEmpty() ? Optional.empty() : Optional.of(new PunishmentTerms(duration, reason));
    }

    private static Duration toDuration(String amount, String unit) {
        long secondsPerUnit = switch (unit.toLowerCase()) {
            case "m" -> 60;
            case "h" -> 60 * 60;
            case "d" -> 24 * 60 * 60;
            default -> 7 * 24 * 60 * 60;
        };
        long count = Long.parseLong(amount);
        if (count == 0 || count > LONGEST.toSeconds() / secondsPerUnit) {
            throw new IllegalArgumentException("duration out of range: " + amount + unit);
        }
        return Duration.ofSeconds(count * secondsPerUnit);
    }

    /** @return the expiry of a punishment issued now, or {@code null} if permanent. */
    public Instant expiration(Instant now) {
        return this.duration == null ? null : now.plus(this.duration);
    }

    public String describeLength() {
        return this.duration == null ? "permanently" : "for " + TimeUtil.format(this.duration.toMillis());
    }

}
