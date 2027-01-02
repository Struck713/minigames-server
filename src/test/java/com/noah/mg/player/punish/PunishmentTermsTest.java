package com.noah.mg.player.punish;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PunishmentTermsTest {

    private static Optional<PunishmentTerms> parse(String words) {
        return PunishmentTerms.parse(words.isEmpty() ? new String[0] : words.split(" "));
    }

    @Test
    void readsEachDurationUnit() {
        assertEquals(Duration.ofMinutes(30), parse("30m spam").orElseThrow().duration());
        assertEquals(Duration.ofHours(12), parse("12h spam").orElseThrow().duration());
        assertEquals(Duration.ofDays(7), parse("7d spam").orElseThrow().duration());
        assertEquals(Duration.ofDays(14), parse("2W spam").orElseThrow().duration());
    }

    @Test
    void reasonFollowsTheDuration() {
        assertEquals("being very rude", parse("7d being very rude").orElseThrow().reason());
    }

    @Test
    void wordThatIsNotADurationStartsTheReason() {
        for (String words : new String[] { "spamming chat", "7days of spam", "d7 spam", "-1d spam", "1.5h spam", "10 spam" }) {
            PunishmentTerms terms = parse(words).orElseThrow();
            assertNull(terms.duration(), words);
            assertEquals(words, terms.reason());
        }
    }

    @Test
    void reasonIsRequired() {
        assertEquals(Optional.empty(), parse(""));
        assertEquals(Optional.empty(), parse("7d"));
    }

    @Test
    void rejectsZeroAndOverlongDurations() {
        for (String word : new String[] { "0m", "0d", "99999999999999999999d", "9223372036854775807w", "36501d" }) {
            assertThrows(IllegalArgumentException.class, () -> parse(word + " spam"), word);
        }
        assertEquals(Duration.ofDays(36500), parse("36500d spam").orElseThrow().duration());
    }

}
